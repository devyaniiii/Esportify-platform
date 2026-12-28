-- Oracle XE 11g / SQL*Plus. Run as ESPORTIFY after USERS and TEAMS exist.
-- Stop application writes and use a fresh session. Oracle commits DDL.
-- Run with @02_team_ownership.sql from the folder containing this file.
-- Existing teams require a confirmed local account mapping for each team.
-- If ORA-20004 appears, inspect the unassigned teams and accounts:
-- SELECT team_id, team_name FROM teams WHERE owner_user_id IS NULL;
-- SELECT id, username FROM users;
-- For each verified pair run the following manually in SQL*Plus:
-- UPDATE teams SET owner_user_id = &verified_user_id
-- WHERE team_id = &verified_team_id AND owner_user_id IS NULL;
-- Verify the assignments before COMMIT. Then run this script again.
-- Never assume a team ID equals its owner's user ID.
SET SERVEROUTPUT ON
SET SQLBLANKLINES ON
DECLARE
  n NUMBER;
  nullable_flag VARCHAR2(1);
BEGIN
  IF USER <> 'ESPORTIFY' OR SYS_CONTEXT('USERENV','CURRENT_SCHEMA') <> 'ESPORTIFY' THEN
    RAISE_APPLICATION_ERROR(-20001, 'Connect as ESPORTIFY in its own schema.');
  END IF;
  SELECT COUNT(*) INTO n FROM user_tab_columns
    WHERE (table_name='USERS' AND column_name='ID')
       OR (table_name='TEAMS' AND column_name='TEAM_ID');
  IF n <> 2 THEN
    RAISE_APPLICATION_ERROR(-20002, 'Create USERS and TEAMS first.');
  END IF;
  SELECT COUNT(*) INTO n FROM user_tab_columns
    WHERE table_name='TEAMS' AND column_name='OWNER_USER_ID';
  IF n=0 THEN
    EXECUTE IMMEDIATE 'ALTER TABLE teams ADD owner_user_id NUMBER(19)';
  END IF;
  SELECT COUNT(*) INTO n FROM user_tab_columns
    WHERE table_name='TEAMS' AND column_name='OWNER_USER_ID'
      AND data_type='NUMBER' AND data_precision=19 AND data_scale=0;
  IF n<>1 THEN
    RAISE_APPLICATION_ERROR(-20003, 'Check existing OWNER_USER_ID type. Expected NUMBER(19).');
  END IF;
  SELECT COUNT(*) INTO n FROM user_constraints
    WHERE constraint_name='FK_TEAMS_OWNER';
  IF n=0 THEN
    EXECUTE IMMEDIATE 'ALTER TABLE teams ADD CONSTRAINT fk_teams_owner FOREIGN KEY (owner_user_id) REFERENCES users(id)';
  END IF;
  SELECT COUNT(*) INTO n FROM user_constraints fk
    JOIN user_cons_columns c ON c.constraint_name=fk.constraint_name
    JOIN user_cons_columns p ON p.constraint_name=fk.r_constraint_name AND p.position=c.position
    WHERE fk.constraint_name='FK_TEAMS_OWNER' AND fk.constraint_type='R'
      AND fk.table_name='TEAMS' AND c.column_name='OWNER_USER_ID'
      AND fk.r_owner=USER AND p.table_name='USERS' AND p.column_name='ID'
      AND fk.status='ENABLED' AND fk.validated='VALIDATED'
      AND (SELECT COUNT(*) FROM user_cons_columns x WHERE x.constraint_name=fk.constraint_name)=1;
  IF n<>1 THEN
    RAISE_APPLICATION_ERROR(-20005, 'Review FK_TEAMS_OWNER definition and status.');
  END IF;
  SELECT COUNT(*) INTO n FROM user_ind_columns c
    JOIN user_indexes i ON i.index_name=c.index_name
    WHERE c.table_name='TEAMS' AND c.column_name='OWNER_USER_ID'
      AND c.column_position=1 AND i.status='VALID';
  IF n=0 THEN
    EXECUTE IMMEDIATE 'CREATE INDEX idx_teams_owner ON teams(owner_user_id)';
  END IF;
  EXECUTE IMMEDIATE 'SELECT COUNT(*) FROM teams WHERE owner_user_id IS NULL' INTO n;
  IF n>0 THEN
    RAISE_APPLICATION_ERROR(-20004, n || ' unassigned teams. Follow the mapping instructions at the top of this file, commit and rerun.');
  END IF;
  SELECT nullable INTO nullable_flag FROM user_tab_columns
    WHERE table_name='TEAMS' AND column_name='OWNER_USER_ID';
  IF nullable_flag='Y' THEN
    EXECUTE IMMEDIATE 'ALTER TABLE teams MODIFY owner_user_id NOT NULL';
  END IF;
  DBMS_OUTPUT.PUT_LINE('Team ownership migration complete.');
END;
/
