import api from "./api";

// Display all tournaments
export const getAllTournaments = () => {
    return api.get("/tournaments");
};

// Display tournament by ID
export const getTournamentById = (id) => {
    return api.get(`/tournaments/${id}`);
};

// Search and filter tournaments
export const filterTournaments = (filters) => {
    return api.get("/tournaments", {
        params: filters
    });
};

// Add tournament
export const createTournament = (data, auth) => {
    return api.post("/tournaments", data, { auth });
};

// Update tournament
export const updateTournament = (id, data, auth) => {
    return api.put(`/tournaments/${id}`, data, { auth });
};

// Delete tournament
export const deleteTournament = (id, auth) => {
    return api.delete(`/tournaments/${id}`, { auth });
};

// Update tournament slots
export const updateTournamentSlots = (id, slots, auth) => {
    return api.patch(`/tournaments/${id}/slots`, {
        slots
    }, { auth });
};

// Update tournament status
export const updateTournamentStatus = (id, status, auth) => {
    return api.patch(`/tournaments/${id}/status`, {
        status
    }, { auth });
};