import { useState } from "react";
import { Link } from "react-router-dom";
import BookingLayout from "./BookingLayout.jsx";
import { actions, historyForTeams, problem, receiptUrl, closedReason } from "../services/bookingFlow.js";

function History({ initial }) {
  const [rows,setRows] = useState(initial);
  const [filter,setFilter] = useState("all");
  const [busy,setBusy] = useState("");
  const [error,setError] = useState("");
  const [notice,setNotice] = useState("");
  const visible = rows.filter(b => filter === "all" || b.kind === filter);
  async function cancel(b) {
    if (busy || !window.confirm("Cancel " + b.title + " for " + b.team + "?")) return;
    setBusy(b.key);
    setError("");
    setNotice("");
    try {
      const result = await actions[b.kind].cancel(b.id);
      if (result.status !== "CANCELLED") throw new Error("Check status");
      setRows(old => old.map(r => r.key === b.key ? {...r,status:result.status} : r));
      setNotice(b.title + " cancelled for " + b.team + ".");
    } catch(e) {
      setError(problem(e) + " Refresh to check the current status.");
    } finally {
      setBusy("");
    }
  }
  return <>
    <div className="dash-actions">
      {["all","scrim","tournament"].map(k => <button key={k} aria-pressed={filter === k}
        className={"dash-btn" + (k === filter ? "" : " dash-btn-ghost")} onClick={() => setFilter(k)}>
        {k === "all" ? "All" : actions[k].label}</button>)}
      <Link to="/team-registration" className="dash-btn">Book a slot</Link>
    </div>
    {error && <p role="alert">{error}</p>}
    {notice && <p role="status">{notice}</p>}
    {!visible.length && <p>No bookings in this category.</p>}
    <div className="dash-list">
      {visible.map(b => {
        const current = b.status === "CONFIRMED" || b.status === "REGISTERED";
        const reason = b.event && closedReason(b.event);
        const cancellable = current && b.event && (!reason || reason === "Full");
        return <article className="dash-card booking-card" key={b.key}>
          <div className="booking-main">
            <div className="booking-top">
              <span className="dash-badge dash-badge-purple">{actions[b.kind].label} · #{b.id}</span>
              <span className={"dash-badge " + (current ? "dash-badge-green" : "dash-badge-red")}>{b.status}</span>
            </div>
            <h2 className="booking-title">{b.title}</h2>
            <p>{b.team} · {b.event?.date} {b.event?.time}</p>
          </div>
          <div className="dash-actions">
            <Link className="dash-btn dash-btn-ghost" to={receiptUrl(b.kind,b.id)}>Details</Link>
            {cancellable && <button className="dash-btn dash-btn-danger" disabled={!!busy} onClick={() => cancel(b)}>
              {busy === b.key ? "Cancelling…" : "Cancel"}</button>}
          </div>
        </article>;
      })}
    </div>
  </>;
}

export default function MyBookings() {
  return <BookingLayout title="My bookings" load={historyForTeams}>{rows => <History initial={rows}/>}</BookingLayout>;
}
