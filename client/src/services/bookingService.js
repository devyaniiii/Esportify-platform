import api from "./api.js";

// 1. Book scrim
export const createBooking = async (teamId, scrimId) => {
    const response = await api.post("/bookings", {
        teamId,
        scrimId
    });

    return response.data;
};

// 2. Get booking details
export const getBookingById = async (bookingId) => {
    const response = await api.get(
        `/bookings/${bookingId}`
    );

    return response.data;
};

// 3. Get team booking history
export const getTeamBookings = async (teamId) => {
    const response = await api.get(
        `/bookings/team/${teamId}`
    );

    return response.data;
};

// 4. Cancel booking
export const cancelBooking = async (bookingId) => {
    const response = await api.patch(
        `/bookings/${bookingId}/cancel`
    );

    return response.data;
};