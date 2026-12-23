import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import BookingLayout from "./BookingLayout.jsx";
import { actions, catalog, closedReason, problem, receiptUrl } from "../services/bookingFlow.js";

function Picker({data}) {
  const { state, search } = useLocation();
  const query = new URLSearchParams(search);
  const navigate = useNavigate();
  const raw = state?.event || state?.scrim || state?.tournament || state;
  const id = query.get("id") || raw?.id || raw?.scrimId || raw?.tournamentId;
  const type = query.get("type") || raw?.type || raw?.kind ||
    (raw?.scrimId || state?.scrim ? "scrim" : raw?.tournamentId || state?.tournament ? "tournament" : "");
  const passed = id && type ? {id, type} : null;
  const teams = data.teams.filter(t => t.status === "ACTIVE");
  const initial = data.events.find(e => e.kind === String(passed?.type).toLowerCase()
    && String(e.id) === String(passed?.id));
  const [key,setKey] = useState(initial?.key || "");
  const [teamId,setTeamId] = useState(String(teams[0]?.teamId ?? ""));
  const [busy,setBusy] = useState(false);
  const [error,setError] = useState("");
  const event = data.events.find(e => e.key === key);
  const team = teams.find(t => String(t.teamId) === teamId);
  async function confirm() {
    if (!team || !event || closedReason(event) || busy) return;
    setBusy(true);
    setError("");
    try {
      const result = await actions[event.kind].create(team.teamId, event.id);
      navigate(receiptUrl(event.kind, result.bookingId ?? result.registrationId), {replace:true});
    } catch (e) {
      setError(problem(e));
      setBusy(false);
    }
  }
  if (!teams.length) return <section className="dash-card"><p>You need an active team to reserve a slot.</p>
    <Link className="dash-btn" to="/my-teams">Create a team</Link></section>;
  return <>
    <section className="dash-card dash-section">
      <h2 className="dash-card-title">Choose a scrim or tournament</h2>
      {passed && !initial && <p>Select your event below to confirm its details.</p>}
      {!data.events.length && <p>No events available.</p>}
      <div className="event-grid">{data.events.map(e => {
        const reason = closedReason(e);
        return <button key={e.key} disabled={busy || !!reason} aria-pressed={key === e.key}
          className={"event-card" + (key === e.key ? " event-card-active" : "")}
          onClick={() => {setKey(e.key);setError("");}}>
          <span className="event-card-top"><span className="dash-badge dash-badge-purple">{actions[e.kind].label} #{e.id}</span>
          <span>{reason || (Number.isFinite(e.left) ? e.left + " slots left" : "Check availability")}</span></span>
          <span className="event-title">{e.title}</span>
          <span className="event-meta">{e.date} · {e.time} · {e.mode}</span>
          <span className="event-fee">{e.fee}</span>
        </button>;
      })}</div>
    </section>
    <section className="dash-card dash-section">
      <label>Active team
        <select disabled={busy} value={teamId} onChange={e => {setTeamId(e.target.value);setError("");}}>
          {teams.map(t => <option key={t.teamId} value={t.teamId}>{t.teamName} · #{t.teamId}</option>)}
        </select>
      </label>
      <p>Captain · {team?.captainName}</p>
      {event && <p>{event.title} · Listed fee {event.fee}. No payment is collected here.</p>}
      {error && <p role="alert">{error}</p>}
      <button className="dash-btn" onClick={confirm} disabled={busy || !event || !!closedReason(event)}>
        {busy ? "Saving…" : !event ? "Select an event" : closedReason(event) || (event.kind === "scrim" ? "Confirm booking" : "Confirm registration")}
      </button>
    </section>
  </>;
}

export default function TeamRegistration() {
  return <BookingLayout title="Book your slot" load={catalog}>{data => <Picker data={data}/>}</BookingLayout>;
}
