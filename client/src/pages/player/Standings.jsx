import { useEffect, useState } from "react";
import { getTeamResults, getScrimLeaderboard, getTournamentLeaderboard } from "../../services/matchResultService.js";
import { standing } from "../../services/playerStats.js";

function Results({item}) {
  const [rows,setRows] = useState(null);
  const [failed,setFailed] = useState(false);
  const byTeam = item.kind === "team";
  useEffect(() => {
    let active = true;
    const fetchRows = byTeam ? getTeamResults : item.kind === "scrim" ? getScrimLeaderboard : getTournamentLeaderboard;
    fetchRows(item.id).then(list => {
      if (!Array.isArray(list)) throw new Error("Expected an array");
      if (active) setRows(list);
    }).catch(() => {if (active) setFailed(true);});
    return () => {active = false;};
  }, [item.id,item.kind,byTeam]);
  if (failed) return <p role="alert">Unable to load results. Select Refresh to try again.</p>;
  if (!rows) return <p role="status">Loading results…</p>;
  if (!rows.length) return <p>No results have been posted for this selection.</p>;
  const headings = byTeam ? ["Event","Match","Placement","Kills","Points"] : ["Rank","Team","Matches","Kills","Points"];
  return <div className="ep-table"><table>
    <caption>{item.title} · #{item.id}</caption>
    <thead><tr>{headings.map(h => <th key={h} scope="col">{h}</th>)}</tr></thead>
    <tbody>{rows.map((row,i) => {
      const s = standing(row);
      const cells = byTeam ? [
        row.scrimId != null ? "Scrim #" + row.scrimId : "Tournament #" + (row.tournamentId ?? "—"),
        row.matchNumber, row.placement, s.kills, s.points
      ] : [s.rank,s.team,s.matches,s.kills,s.points];
      return <tr key={row.resultId ?? row.teamId + "-" + i}>{cells.map((v,j) => <td key={headings[j]}>{v ?? "—"}</td>)}</tr>;
    })}</tbody>
  </table></div>;
}

export default function Standings({ data }) {
  const [kind,setKind] = useState("tournament");
  const [selected,setSelected] = useState("");
  const choices = kind === "team" ? data.teams.map(t => ({kind,id:t.teamId,title:t.teamName}))
    : data.events.filter(e => e.kind === kind);
  const item = choices.find(e => String(e.id) === selected) || choices[0];
  return <section className="dash-card">
    <h2 className="dash-card-title">Leaderboard and team history</h2>
    <div className="ep-choices">
      <label>View<select value={kind} onChange={e=>{setKind(e.target.value);setSelected("");}}>
        <option value="tournament">Tournament leaderboard</option>
        <option value="scrim">Scrim leaderboard</option>
        <option value="team">My team’s match history</option>
      </select></label>
      {item && <label>{kind === "team" ? "Team" : "Event"}<select value={item.id} onChange={e=>setSelected(e.target.value)}>
        {choices.map(e=><option key={e.id} value={e.id}>{e.title} · #{e.id}</option>)}
      </select></label>}
    </div>
    {item ? <Results key={kind + "-" + item.id} item={item}/> : <p>No entries available.</p>}
  </section>;
}
