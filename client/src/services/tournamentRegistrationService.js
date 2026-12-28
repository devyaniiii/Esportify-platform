import api from "./api.js";

// 1. Register team for tournament
export const registerForTournament = async (
    teamId,
    tournamentId
) => {
    const response = await api.post(
        "/tournament-registrations",
        {
            teamId,
            tournamentId
        }
    );

    return response.data;
};

// 2. Get registration details
export const getRegistrationById = async (
    registrationId
) => {
    const response = await api.get(
        `/tournament-registrations/${registrationId}`
    );

    return response.data;
};

// 3. Get team registration history
export const getTeamRegistrations = async (teamId) => {
    const response = await api.get(
        `/tournament-registrations/team/${teamId}`
    );

    return response.data;
};

// 4. Cancel registration
export const cancelRegistration = async (
    registrationId
) => {
    const response = await api.patch(
        `/tournament-registrations/${registrationId}/cancel`
    );

    return response.data;
};