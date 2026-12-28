import { useState, useEffect } from "react";
import { Link, Navigate, useLocation } from "react-router-dom";
import { getCurrentPlayer } from "../auth.js";
import { problem } from "../services/bookingFlow.js";
import "../styles/auth.css";
import "../styles/bookingFlow.css";

function Loader({ load, children }) {
  const [data,setData] = useState(null);
  const [error,setError] = useState("");
  useEffect(() => {
    let active = true;
    load().then(value => { if (active) setData(value); })
      .catch(e => { if (active) setError(problem(e)); });
    return () => { active = false; };
  }, [load]);
  if (error) return <p role="alert">{error}</p>;
  return data ? children(data) : <p role="status">Loading…</p>;
}

export default function BookingLayout({ title, load, children }) {
  const location = useLocation();
  const [version,setVersion] = useState(0);
  if (!getCurrentPlayer()) return <Navigate to="/player/login" replace
    state={{ from: location.pathname + location.search, event: location.state?.event }} />;
  return <main className="dash-page eb-flow"><div className="dash-container">
    <header className="dash-header">
      <h1 className="dash-title">{title}</h1>
      <div className="dash-actions">
        <Link className="dash-btn dash-btn-ghost" to="/player/dashboard">Dashboard</Link>
        <Link className="dash-btn dash-btn-ghost" to="/my-teams">My teams</Link>
        <Link className="dash-btn dash-btn-ghost" to="/my-bookings">My bookings</Link>
        <button className="dash-btn dash-btn-ghost" onClick={() => setVersion(v => v+1)}>Refresh</button>
      </div>
    </header>
    <Loader key={location.key + "-" + version} load={load}>{children}</Loader>
  </div></main>;
}
