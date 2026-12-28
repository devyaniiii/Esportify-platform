import api from "./api.js";

export async function submitResult(result) {
  return (await api.post("/results", result)).data;
}
export async function getResultById(resultId) {
  return (await api.get(`/results/${resultId}`)).data;
}
export async function getTeamResults(teamId) {
  return (await api.get(`/results/team/${teamId}`)).data;
}
export async function getScrimLeaderboard(scrimId) {
  return (await api.get(`/results/scrim/${scrimId}/leaderboard`)).data;
}
export async function getTournamentLeaderboard(tournamentId) {
  return (await api.get(`/results/tournament/${tournamentId}/leaderboard`)).data;
}
