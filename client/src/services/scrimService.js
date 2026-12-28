import api from "./api";

// Display all scrims
export const getAllScrims = () => {
    return api.get("/scrims");
};

// Display scrim by ID
export const getScrimById = (id) => {
    return api.get(`/scrims/${id}`);
};

// Search scrims
export const searchScrims = (search) => {
    return api.get("/scrims", {
        params: { search }
    });
};

// Filter scrims
export const filterScrims = (filters) => {
    return api.get("/scrims", {
        params: filters
    });
};

// Add scrim
export const createScrim = (data, auth) => {
    return api.post("/scrims", data, { auth });
};

// Update scrim
export const updateScrim = (id, data, auth) => {
    return api.put(`/scrims/${id}`, data, { auth });
};

// Delete scrim
export const deleteScrim = (id, auth) => {
    return api.delete(`/scrims/${id}`, { auth });
};

// Update slots
export const updateScrimSlots = (id, slots, auth) => {
    return api.patch(`/scrims/${id}/slots`, {
        slots
    }, { auth });
};