import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  getMyTeams, createTeam, updateTeam, deactivateTeam, getTeamMembers,
  addTeamMember, updateTeamMember, removeTeamMember, changeCaptain
} from "../services/teamService.js";
import "../styles/myTeams.css";

function errorText(error) {
  const status = error.response?.status;
  return ({
    400: "Check the names, BGMI IDs and team status.",
    401: "Please sign in again.",
    403: "Your account cannot perform this action.",
    404: "Team or member unavailable. Refresh the list.",
    409: "Check for a duplicate player or a conflict with an existing record."
  })[status] || "Could not confirm the request. Refresh before retrying.";
}

function Field({ name, label, value, limit, locked = false, optional = false }) {
  const idField = /bgmi/i.test(name);
  return <label>{label}
    <input name={name} defaultValue={value ?? ""} required={!optional}
      readOnly={locked} maxLength={limit} inputMode={idField ? "numeric" : "text"}
      pattern={idField ? "[0-9]{8,12}" : optional ? undefined : ".*\\S.*"}
      title={idField ? "Enter 8 to 12 digits" : undefined} />
  </label>;
}

function fields(form) {
  return Object.fromEntries([...new FormData(form)].map(([k, v]) => [k, v.trim()]));
}

export default function MyTeams() {
  const [teams, setTeams] = useState([]);
  const [selected, setSelected] = useState(null);
  const [members, setMembers] = useState([]);
  const [editor, setEditor] = useState(null);
  const [busy, setBusy] = useState(true);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [revision, setRevision] = useState(0);
  const team = teams.find(t => t.teamId === selected);
  const active = team?.status === "ACTIVE";

  useEffect(() => {
    let current = true;
    async function load() {
      setBusy(true);
      setError("");
      setMembers([]);
      try {
        const list = await getMyTeams();
        if (!Array.isArray(list)) throw new Error("Unexpected team response");
        if (!current) return;
        setTeams(list);
        const id = list.some(t => t.teamId === selected) ? selected : list[0]?.teamId;
        if (id != null && id !== selected) {
          setSelected(id);
          return;
        }
        if (id != null) {
          const roster = await getTeamMembers(id);
          if (!Array.isArray(roster)) throw new Error("Unexpected roster response");
          if (current) setMembers(roster);
        }
      } catch (e) {
        if (current) setError(errorText(e));
      } finally {
        if (current) setBusy(false);
      }
    }
    load();
    return () => { current = false; };
  }, [selected, revision]);

  function open(kind, member) {
    setEditor({kind, member});
    setError("");
    setNotice("");
  }

  async function save(action, message, created = false) {
    if (busy) return;
    setBusy(true);
    setNotice("");
    setError("");
    try {
      const result = await action();
      if (created) setSelected(result.teamId);
      setEditor(null);
      setNotice(message);
      setRevision(n => n + 1);
    } catch (e) {
      setError(errorText(e));
      setBusy(false);
    }
  }

  function submit(event) {
    event.preventDefault();
    const body = fields(event.currentTarget);
    if (editor.kind === "new") return save(() => createTeam(body), "Team created.", true);
    if (editor.kind === "edit") return save(() => updateTeam(selected, body), "Team updated.");
    body.playerRole = editor.member?.playerRole || "PLAYER";
    if (editor.member) return save(() => updateTeamMember(selected, editor.member.memberId, body), "Member updated.");
    return save(() => addTeamMember(selected, body), "Member added.");
  }

  const draft = editor?.kind === "edit" ? team : null;
  return <main className="et-page">
    <div className="et-shell">
      <Link to="/player/dashboard">← Player dashboard</Link>
      <header><h1>My teams</h1>
        <div><button disabled={busy} onClick={() => {setEditor(null); setNotice(""); setRevision(n => n + 1);}}>Refresh</button>
        <button className="et-primary" disabled={busy} onClick={() => open("new")}>+ Create team</button></div>
      </header>
      {notice && <p role="status">{notice}</p>}
      {error && <p role="alert">{error}</p>}
      {busy && <p role="status">Updating teams…</p>}
      {editor && <form key={editor.kind + (editor.member?.memberId ?? "")} onSubmit={submit}>
        <h2>{editor.kind === "member" ? editor.member ? "Edit member" : "Add member" : draft ? "Edit team" : "Create team"}</h2>
        <fieldset disabled={busy}>
          {editor.kind === "member" ? <>
            <Field name="playerName" label="Player name" value={editor.member?.playerName} limit={100}/>
            <Field name="bgmiId" label="BGMI ID" value={editor.member?.bgmiId} limit={12}/>
          </> : <>
            <Field name="teamName" label="Team name" value={draft?.teamName} limit={100}/>
            <Field name="captainName" label="Captain name" value={draft?.captainName} limit={100}/>
            <Field name="captainBgmiId" label={draft ? "Captain BGMI ID (use Make captain to change)" : "Captain BGMI ID"} value={draft?.captainBgmiId} limit={12} locked={!!draft}/>
            <Field name="description" label="Description (optional)" value={draft?.description} limit={255} optional/>
          </>}
        </fieldset>
        <button className="et-primary" disabled={busy}>Save</button>
        <button type="button" disabled={busy} onClick={() => {setEditor(null);setError("");}}>Cancel</button>
      </form>}
      {!busy && !error && !teams.length && !editor && <p>Create your first team to start building your squad.</p>}
      {!editor && !busy && !error && team && <>
        <label>Choose a team
          <select value={selected} onChange={e => {setNotice(""); setBusy(true);setSelected(Number(e.target.value));}}>
            {teams.map(t => <option key={t.teamId} value={t.teamId}>{t.teamName} · #{t.teamId}</option>)}
          </select>
        </label>
        <section>
          <small>{team.status}</small>
          <h2>{team.teamName}</h2>
          <p>{team.description}</p>
          <p>Captain · {team.captainName} · {team.captainBgmiId}</p>
          {active && <>
            <button onClick={() => open("edit")}>Edit team</button>
            <button onClick={() => {
              if (window.confirm("Deactivate " + team.teamName + "? There is no reactivation button.")) save(() => deactivateTeam(selected), "Team deactivated.");
            }}>Deactivate</button>
          </>}
        </section>
        <section>
          <header><h2>Members ({members.length})</h2>
            {active && <button className="et-primary" onClick={() => open("member")}>+ Add member</button>}
          </header>
          {!members.length && <p>No additional players yet.</p>}
          {members.map(m => <article key={m.memberId}>
            <strong>{m.playerName}</strong> · {m.bgmiId} · {m.playerRole}
            {active && <div>
              <button onClick={() => open("member", m)}>Edit</button>
              <button onClick={() => {
                if (window.confirm("Make " + m.playerName + " captain? The current captain will become a player. Team ownership stays unchanged.")) save(() => changeCaptain(selected, m.memberId), "Captain changed.");
              }}>Make captain</button>
              <button onClick={() => {
                if (window.confirm("Remove " + m.playerName + " from this team?")) save(() => removeTeamMember(selected, m.memberId), "Member removed.");
              }}>Remove</button>
            </div>}
          </article>)}
        </section>
      </>}
    </div>
  </main>;
}
