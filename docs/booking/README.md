# Esportify | Teams and bookings

This guide covers the integrated player branch feature/booking-backend at 0c0b90f. Run terminal commands from the repository root unless a directory change is shown. The examples assume Windows PowerShell, Oracle XE 11g, Java 17 and a Node installation compatible with the client lockfile.

## Existing database

Keep all current tables and data. Open SQL*Plus from the repository root with `sqlplus /nolog`, then enter these lines. Type the schema password only at the prompt.

```sql
CONNECT ESPORTIFY
SHOW USER
@docs/booking/check-oracle.sql
```

The report reads metadata, checks ownership, compares slot counts against active records and summarizes points. Expect 9 tables, 9 sequences, the ownership column marked N for nullable, one enabled owner FK and 5 valid named indexes. Investigate any missing objects, Oracle errors or consistency rows before editing data. A mismatch can also come from manual slot operations. Do not adjust counters blindly.

## New teammate with an empty database

Use a separate development XE instance. Have the local DBA provision an empty ESPORTIFY account with CREATE SESSION, CREATE TABLE, CREATE SEQUENCE and adequate quota on USERS. Each developer chooses their own password. Git does not copy Oracle rows.

The standalone fresh-oracle.sql is a proposed baseline reconstructed from the two authentication entities, event schema, booking export and ownership change. It assumes Spring's snake_case column mapping. It needs a trial on a disposable Oracle XE instance before adoption. It requires an empty ESPORTIFY schema and stops on SQL errors. DDL commits implicitly. After failure inspect partial objects with the DBA. Do not rerun on a populated database.

From SQL*Plus opened at the repository root, on that empty instance only:

```sql
CONNECT ESPORTIFY
SHOW USER
@docs/booking/fresh-oracle.sql
@docs/booking/check-oracle.sql
```

Use this baseline once instead of replaying any of the existing events, booking or ownership scripts. It creates no logins in the application, demo events or admin accounts. Register test users through the app. Ask an authorized organizer to create future free test events. For existing legacy systems plan a separate migration and verify the actual owner of every team. Never assign all teams to a sample user.

## Start the backend

Use a separate PowerShell window. Keep it open. The temporary signing key changes when this block is rerun, so sign in again. Use a shared secret manager for a deployed environment.

```powershell
Set-Location .\server\esportify-backend
$env:SPRING_PROFILES_ACTIVE = "jwt-integration"
$env:SERVER_ADDRESS = "127.0.0.1"
$env:SERVER_PORT = "8081"
$env:SPRING_JPA_HIBERNATE_DDL_AUTO = "none"
$env:SEED_EVENTS = "false"
$env:SPRING_DATASOURCE_URL = "jdbc:oracle:thin:@//localhost:1521/XE"
$env:SPRING_DATASOURCE_USERNAME = "ESPORTIFY"
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("",(Read-Host "Oracle password" -AsSecureString)).Password
$env:SPRING_DATASOURCE_PASSWORD = $env:DB_PASSWORD
$key = New-Object byte[] 64
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($key)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($key)
$env:JWT_EXPIRATION = "3600000"
.\mvnw.cmd spring-boot:run
```

Wait for Tomcat on 8081. Do not share environment values, login responses or authorization headers.

## Client and checks

Stop Vite before reinstalling dependencies. In a second terminal run the following from the repository root. Stop at any failed command.

```powershell
node .\docs\booking\check-ui.cjs
Set-Location .\client
npm ci
npm run build
npm run dev
```

Open http://localhost:5173. Verify that the client forwards /api to the backend on 8081. The Node checks use fixture data and import eventRules.mjs directly. They do not test HTTP, React rendering or Oracle. Run Maven tests with .\mvnw.cmd test in the configured backend terminal against a disposable test database. Inspect the test profile and avoid a shared database.

## One integration pass

1. Log in with a player account. Create a team, edit its description, add a member and test captain change. Refresh the roster before using any member ID.
2. Record slot counts for a future scrim and upcoming tournament. Reserve each once. Expect one new active row and one fewer free slot per event. Repeat each attempt. The active counts must remain unchanged.
3. Check receipts, team history and dashboard. The same numeric ID can identify different event types. Confirm the type on every receipt.
4. With a second test user, verify that the first team's private records are absent and private detail requests are denied. Return to the owner account.
5. Cancel only the two new reservations. Verify the restored slot counts, cancellation history and updated profile. Run check-oracle.sql. The dashboard total includes cancelled entries.
6. Compare the leaderboard with the score totals in the report. Empty events can have no results.
7. Log out. Verify the old token is rejected on GET /api/users/me. Clear local test credentials.

## Pull request

From the repository root fetch origin. Check git diff --stat origin/main...HEAD and git log --oneline origin/main..HEAD. Compare other feature branches separately before deciding what to integrate. Open a draft PR from feature/booking-backend to main if main is the agreed target. Ask the auth and events owners to review security rules and data setup. Record test results, including any checks still pending. Avoid attaching data exports, JWTs, passwords or local configuration.
