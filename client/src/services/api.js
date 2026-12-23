import axios from "axios";

const api = axios.create({ baseURL: "/api", headers: { "Content-Type": "application/json" } });
const key = "esportify.player.jwt.v1";

export function session() {
  try {
    const value = JSON.parse(sessionStorage.getItem(key));
    return value?.token && value?.user?.email ? value : null;
  } catch {
    return null;
  }
}

export function storeSession(token, profile) {
  const { username, email, fullName, phoneNumber, role } = profile;
  const user = { username, email, fullName, phone: phoneNumber || "", role, id: profile.id ?? profile.userId };
  sessionStorage.setItem(key, JSON.stringify({ token, user }));
  return user;
}

export function clearSession() {
  sessionStorage.removeItem(key);
}

api.interceptors.request.use(config => {
  const url = new URL(api.getUri(config), window.location.origin);
  if (url.origin !== window.location.origin || !url.pathname.startsWith("/api/")) {
    throw new Error("Unexpected API destination");
  }
  if (!["/api/auth/login", "/api/auth/register"].includes(url.pathname)) {
    const token = session()?.token;
    if (token && !config.headers.Authorization) config.headers.Authorization = "Bearer " + token;
  }
  return config;
});

api.interceptors.response.use(response => response, error => {
  const token = session()?.token;
  if (error.response?.status === 401 && token &&
      error.config?.headers?.Authorization === "Bearer " + token) {
    clearSession();
    window.location.replace("/player/login");
  }
  return Promise.reject(error);
});

export default api;
