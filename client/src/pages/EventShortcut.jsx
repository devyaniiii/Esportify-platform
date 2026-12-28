import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import { getAllScrims } from "../services/scrimService.js";
import { getAllTournaments } from "../services/tournamentService.js";
import { eventInfo, closedReason } from "../services/bookingFlow.js";
import "../styles/playerStats.css";

export default function EventShortcut({ kind }) {
  const [events, setEvents] = useState(null);
  const [choice, setChoice] = useState("");
  const [error, setError] = useState(false);
  const scrim = kind === "scrim";
  useEffect(() => {
    let active = true;
    const fetchEvents = kind === "scrim" ? getAllScrims : getAllTournaments;
    fetchEvents().then(({ data }) => {
      const open = data.map(row => eventInfo(row, kind)).filter(e => !closedReason(e));
      if (active) setEvents(open);
    }).catch(() => { if (active) setError(true); });
    return () => { active = false; };
  }, [kind]);
  if (error) return <aside className="ep-shortcut"><Link to="/team-registration">Check available events</Link></aside>;
  if (!events?.length) return null;
  const selected = events.find(e => String(e.id) === choice) || events[0];
  return <aside className="ep-shortcut">
    <label>Open {scrim ? "scrims" : "tournaments"}
      <select value={selected.id} onChange={e=>setChoice(e.target.value)}>
        {events.map(e=><option key={e.key} value={e.id}>#{e.id} · {e.title} · {e.date} · {e.fee}</option>)}
      </select>
    </label>
    <Link className="btn btn-primary" to={"/team-registration?type=" + kind + "&id=" + selected.id}
      state={{event:{type:kind,id:selected.id}}}>{scrim ? "Book now" : "Register now"}</Link>
  </aside>;
}
