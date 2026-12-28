import { receiptUrl } from "../../services/bookingFlow.js";
import { useState, useEffect } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { getCurrentPlayer, logoutPlayer } from "../../auth.js";
import { loadStats } from "../../services/playerStats.js";
import Standings from "./Standings.jsx";
import "../../styles/auth.css";
import "../../styles/portal.css";
import "../../styles/playerStats.css";


const links = [
  ["/my-teams","My teams","Manage players and captains."],
  ["/team-registration","Book a slot","Choose a team and event."],
  ["/my-bookings","My bookings","Review or cancel reservations."],
  ["/scrims","Scrims","Browse custom rooms."],
  ["/tournaments","Tournaments","View dates and prizes."],
  ["/profile","My profile","Edit your contact details."]
];

function Overview({ data }) {
  const open = [...data.scrims, ...data.tournaments];
  const counts = [
    [data.total,"Total bookings"],
    [data.upcoming,"Upcoming bookings"],
    [data.cancelled,"Cancelled bookings"],
    [data.history.filter(b=>b.kind==="scrim" && b.status==="CONFIRMED").length,"Confirmed scrims"],
    [data.history.filter(b=>b.kind==="tournament" && b.status==="REGISTERED").length,"Active registrations"],
    [data.scrims.length,"Open scrims"],
    [data.tournaments.length,"Open tournaments"]
  ];
  const recent = [...data.history].sort((a,b)=>b.date.localeCompare(a.date)).slice(0,5);
  return <>
    <div className="ep-counts">
      {counts.map(([value,label]) =>
        <div className="portal-stat" key={label}><strong>{value}</strong><span>{label}</span></div>)}
    </div>
    <p className="dash-muted">Total bookings include tournament registrations and cancelled entries.</p>
    <div className="ep-bookings-heading">
      <h2 className="portal-heading">Recent bookings</h2>
      <Link to="/my-bookings">View all bookings →</Link>
    </div>
    {recent.length ? <div className="ep-table" tabIndex={0} role="region" aria-label="Recent bookings">
      <table><thead><tr>
        {["Booking","Event","Team","Booked on","Status","Details"].map(h=><th key={h} scope="col">{h}</th>)}
      </tr></thead>
      <tbody>{recent.map(b=><tr key={b.key}>
        <td>{b.kind==="scrim"?"Scrim":"Tournament"} #{b.id}</td>
        <td>{b.title}</td><td>{b.team}</td>
        <td>{b.date ? b.date.slice(0,10) : "—"}</td>
        <td><span className={b.status==="CANCELLED"?"ep-cancel":"ep-current"}>{b.status}</span></td>
        <td><Link to={receiptUrl(b.kind,b.id)}>View details</Link></td>
      </tr>)}</tbody></table>
    </div> : <p>No bookings yet. <Link to="/team-registration">Book a slot</Link></p>}
    <h2 className="portal-heading">Quick actions</h2>
    <div className="portal-links">{links.map(([to,title,text]) =>
      <Link key={to} to={to} className="portal-link-card"><strong>{title}</strong><span>{text}</span></Link>)}</div>
    <h2 className="portal-heading">Open events</h2>
    {!open.length && <p>No open events right now.</p>}
    <div className="dash-list">{open.map(e =>
      <article key={e.key} className="dash-card portal-row">
        <div><small>{e.kind === "scrim" ? "Scrim" : "Tournament"} #{e.id}</small>
          <h3 className="booking-title">{e.title}</h3>
          <p className="dash-muted">{e.date} · {e.time} IST · {e.mode} · {e.fee}</p></div>
        <span className="dash-badge dash-badge-orange">{e.left} slots left</span>
        <Link className="dash-btn dash-btn-small" to="/team-registration" state={{event:{type:e.kind,id:e.id}}}>
          {e.kind === "scrim" ? "Book now" : "Register now"}
        </Link>
      </article>)}</div>
  </>;
}

function Content({board}) {
  const [data,setData] = useState(null);
  const [failed,setFailed] = useState(false);
  useEffect(() => {
    let current = true;
    loadStats().then(d => {if (current) setData(d);}).catch(() => {if (current) setFailed(true);});
    return () => {current = false;};
  },[]);
  if (failed) return <p role="alert">Could not load team and event data. Check the backend and select Refresh.</p>;
  if (!data) return <p role="status">Loading player data…</p>;
  return board ? <Standings data={data}/> : <Overview data={data}/>;
}

export default function PlayerDashboard() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [revision,setRevision] = useState(0);
  const board = params.get("view") === "results";
  const user = getCurrentPlayer();
  return <main className="dash-page ep-stats"><div className="dash-container">
    <header className="dash-header">
      <div><span className="portal-badge">Player dashboard</span>
        <h1 className="dash-title">{board ? "Match results" : "Welcome back, " + (user?.username || "player")}</h1></div>
      <div className="dash-actions">
        <Link to="/" className="dash-btn dash-btn-ghost">Home</Link>
        <Link to="/my-teams" className="dash-btn dash-btn-ghost">My Teams</Link>
        <Link to={board ? "/player/dashboard" : "/player/dashboard?view=results"} className="dash-btn">{board ? "Dashboard" : "Leaderboard"}</Link>
        <button className="dash-btn dash-btn-ghost" onClick={() => setRevision(n=>n+1)}>Refresh</button>
        <button className="dash-btn dash-btn-danger" onClick={() => { logoutPlayer(); navigate("/",{replace:true}); }}>Log out</button>
      </div>
    </header>
    <Content key={revision} board={board}/>
  </div></main>;
}
