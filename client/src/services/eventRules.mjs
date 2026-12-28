export function eventInfo(item, kind) {
  const date = item.startDate || item.date;
  const time = item.time || item.startTime;
  const fee = item.entryFee ?? item.fee;
  return {
    kind, key: kind + "-" + item.id, id: item.id, title: item.title,
    mode: item.mode || item.format, date, time,
    fee: fee == null ? "—" : Number(fee) === 0 ? "Free" : "₹" + fee,
    left: Number(item.available ?? item.availableSlots ?? ((item.slots ?? item.totalSlots) - (item.filled ?? item.filledSlots))),
    status: String(item.status || "").toUpperCase()
  };
}

export function closedReason(e) {
  if (e.kind === "tournament" && e.status !== "UPCOMING") return "Registration closed";
  if (e.date && Date.parse(e.date + "T" + (e.time || "23:59") + "+05:30") <= Date.now()) return "Started";
  if (e.left <= 0) return "Full";
  return "";
}

export function startTime(e) {
  return Date.parse(e.date + "T" + (e.time || "00:00") + "+05:30");
}

export function summarize(events, history, now = Date.now()) {
  const upcoming = e => e && startTime(e) > now &&
    (e.kind === "scrim" || e.status === "UPCOMING");
  const open = events.filter(e => upcoming(e) && e.left > 0)
    .sort((a,b) => startTime(a) - startTime(b));
  return {
    total: history.length,
    upcoming: history.filter(b => ["CONFIRMED","REGISTERED"].includes(b.status) && upcoming(b.event)).length,
    scrims: open.filter(e => e.kind === "scrim"),
    tournaments: open.filter(e => e.kind === "tournament"),
    cancelled: history.filter(b => b.status === "CANCELLED").length
  };
}

export function standing(row) {
  return {
    rank: row.rank ?? row.position ?? "—",
    team: row.teamName ?? row.name ?? (row.teamId != null ? "Team #" + row.teamId : "—"),
    matches: row.matchesPlayed ?? row.totalMatches ?? row.matches ?? "—",
    kills: row.totalKills ?? row.kills ?? "—",
    points: row.totalPoints ?? row.points ?? row.score ?? "—"
  };
}
