import api, { session, storeSession, clearSession } from "./api.js";

export const getCurrentPlayer = () => session()?.user || null;

export async function authenticate(action, body) {
  const { data } = await api.post("/auth/" + action, body);
  const token = data.token || data.accessToken;
  if (!token) throw new Error("Missing token");
  const { data: profile } = await api.get("/users/me", {
    headers: { Authorization: "Bearer " + token }
  });
  if (profile.role !== "USER") throw new Error("Player account required");
  sessionStorage.removeItem("esportify_admin_session");
  return storeSession(token, profile);
}

export async function updateProfile(fullName, phoneNumber) {
  const token = session()?.token;
  if (!token) throw new Error("Login required");
  const { data } = await api.put("/users/me", { fullName, phoneNumber });
  if (session()?.token !== token) throw new Error("Session changed");
  return storeSession(token, data);
}

export function logoutPlayer() {
  const token = session()?.token;
  clearSession();
  if (token) {
    return api.post("/auth/logout", null, {
      headers: { Authorization: "Bearer " + token }
    }).catch(() => window.alert("Signed out locally. Server logout could not be confirmed."));
  }
}
