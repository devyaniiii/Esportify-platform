import { eventInfo } from "./eventRules.mjs";
export { eventInfo, closedReason } from "./eventRules.mjs";
import { getMyTeams } from "./teamService.js";
import { getAllScrims } from "./scrimService.js";
import { getAllTournaments } from "./tournamentService.js";
import { createBooking, getBookingById, getTeamBookings, cancelBooking } from "./bookingService.js";
import { registerForTournament, getRegistrationById, getTeamRegistrations, cancelRegistration } from "./tournamentRegistrationService.js";

export const actions = {
  scrim: { label: "Scrim", create: createBooking, read: getBookingById, list: getTeamBookings, cancel: cancelBooking },
  tournament: { label: "Tournament", create: registerForTournament, read: getRegistrationById, list: getTeamRegistrations, cancel: cancelRegistration }
};

export async function catalog() {
  const [teams, scrims, tournaments] = await Promise.all([getMyTeams(), getAllScrims(), getAllTournaments()]);
  return { teams, events: [
    ...scrims.data.map(e => eventInfo(e, "scrim")),
    ...tournaments.data.map(e => eventInfo(e, "tournament"))
  ] };
}

export function record(kind, row, data) {
  const id = kind === "scrim" ? row.bookingId : row.registrationId;
  const eventId = kind === "scrim" ? row.scrimId : row.tournamentId;
  const event = data.events.find(e => e.key === kind + "-" + eventId);
  const team = data.teams.find(t => String(t.teamId) === String(row.teamId));
  if (!team || !id) throw new Error("Unexpected record");
  return { id, kind, key: kind + "-" + id, event, eventId, team: team.teamName,
    status: row.status, date: row.bookedAt || row.registeredAt || "",
    title: event?.title || actions[kind].label + " #" + eventId };
}

export async function historyForTeams() {
  const data = await catalog();
  const groups = await Promise.all(data.teams.flatMap(team =>
    Object.keys(actions).map(async kind => {
      const rows = await actions[kind].list(team.teamId);
      return rows.map(row => record(kind, row, data));
    })
  ));
  return groups.flat().sort((a,b) => b.date.localeCompare(a.date));
}

export function receiptUrl(kind, id) {
  if (!/^[1-9]\d*$/.test(String(id))) throw new Error("Missing receipt ID");
  return "/booking-confirmation?type=" + kind + "&id=" + id;
}

export async function receipt(kind, id) {
  if (!Object.hasOwn(actions, kind) || !/^[1-9]\d*$/.test(id)) throw new Error("Invalid receipt");
  const [data, row] = await Promise.all([catalog(), actions[kind].read(id)]);
  return record(kind, row, data);
}

export function problem(e) {
  return ({
    400: "Check team status, event time and availability.",
    401: "Please log in again.",
    403: "This account does not have permission.",
    404: "This record is unavailable for your account.",
    409: "This team may already have a reservation, or the status changed. Check My bookings."
  })[e.response?.status] || "Unable to confirm the request. Check My bookings before retrying.";
}
