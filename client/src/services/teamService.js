import api from "./api.js";

// 1. Create team
export const createTeam = async (teamData) => {
    const response = await api.post("/teams", teamData);
    return response.data;
};

// 2. Get logged-in user's teams
export const getMyTeams = async () => {
    const response = await api.get("/teams");
    return response.data;
};

// 3. Get team by ID
export const getTeamById = async (teamId) => {
    const response = await api.get(`/teams/${teamId}`);
    return response.data;
};

// 4. Update team
export const updateTeam = async (teamId, teamData) => {
    const response = await api.put(
        `/teams/${teamId}`,
        teamData
    );
    return response.data;
};

// 5. Deactivate team
export const deactivateTeam = async (teamId) => {
    const response = await api.delete(`/teams/${teamId}`);
    return response.data;
};

// 6. Add team member
export const addTeamMember = async (teamId, memberData) => {
    const response = await api.post(
        `/teams/${teamId}/members`,
        memberData
    );
    return response.data;
};

// 7. Get team members
export const getTeamMembers = async (teamId) => {
    const response = await api.get(
        `/teams/${teamId}/members`
    );
    return response.data;
};

// 8. Update team member
export const updateTeamMember = async (
    teamId,
    memberId,
    memberData
) => {
    const response = await api.put(
        `/teams/${teamId}/members/${memberId}`,
        memberData
    );
    return response.data;
};

// 9. Remove team member
export const removeTeamMember = async (teamId, memberId) => {
    const response = await api.delete(
        `/teams/${teamId}/members/${memberId}`
    );
    return response.data;
};

// 10. Change team captain
export const changeCaptain = async (teamId, memberId) => {
    const response = await api.put(
        `/teams/${teamId}/captain/${memberId}`
    );
    return response.data;
};