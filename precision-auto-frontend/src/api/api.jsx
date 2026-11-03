// During local development, Vite proxies /api to the gateway. This keeps browser
// requests same-origin and avoids localhost/CORS connectivity failures.
const defaultApiBaseUrl = import.meta.env.DEV ? "" : "http://localhost:8080";
const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || defaultApiBaseUrl).replace(/\/$/, "");
const TOKEN_KEY = "precisionauto.access-token";

export const authStorage = {
  getToken: () => sessionStorage.getItem(TOKEN_KEY),
  setToken: (token) => sessionStorage.setItem(TOKEN_KEY, token),
  clear: () => sessionStorage.removeItem(TOKEN_KEY),
};

export async function apiRequest(path, options = {}) {
  const token = authStorage.getToken();
  const headers = new Headers(options.headers);
  if (options.body != null && !headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json");
  }
  if (token) headers.set("Authorization", `Bearer ${token}`);

  let response;
  try {
    response = await fetch(`${API_BASE_URL}${path}`, { ...options, headers });
  } catch (cause) {
    const connection = API_BASE_URL || "the local Vite API proxy";
    const error = new Error(`Unable to reach ${connection}. Check that the API Gateway is running${API_BASE_URL ? " and that VITE_API_BASE_URL is correct" : ""}.`);
    error.cause = cause;
    throw error;
  }

  if (!response.ok) {
    const detail = await response.text();
    if (response.status === 401) {
      authStorage.clear();
      window.dispatchEvent(new Event("precisionauto:unauthorized"));
    }
    const message = response.status === 403
      ? "You are not authorized to perform this action."
      : detail || `Request failed with status ${response.status}.`;
    const error = new Error(message);
    error.status = response.status;
    throw error;
  }

  if (response.status === 204) return null;
  const text = await response.text();
  if (!text) return null;
  return (response.headers.get("content-type") || "").includes("application/json")
    ? JSON.parse(text)
    : text;
}

export function login(credentials) {
  return apiRequest("/api/auth/login", {
    method: "POST",
    body: JSON.stringify(credentials),
  });
}

export function register(credentials) {
  return apiRequest("/api/auth/register", {
    method: "POST",
    body: JSON.stringify(credentials),
  });
}

export const api = {
  bookings: {
    list: () => apiRequest("/api/bookings"),
    create: (booking) => apiRequest("/api/bookings", { method: "POST", body: JSON.stringify(booking) }),
    remove: (id) => apiRequest(`/api/bookings/${id}`, { method: "DELETE" }),
  },
  centers: {
    list: () => apiRequest("/api/service-centers"),
    create: (center) => apiRequest("/api/service-centers", { method: "POST", body: JSON.stringify(center) }),
    update: (id, center) => apiRequest(`/api/service-centers/${id}`, { method: "PUT", body: JSON.stringify(center) }),
  },
  technicians: {
    list: () => apiRequest("/api/technicians"),
    create: (technician) => apiRequest("/api/technicians", { method: "POST", body: JSON.stringify(technician) }),
    setAvailability: (id, available) => apiRequest(`/api/technicians/${id}/availability`, {
      method: "PUT",
      body: JSON.stringify({ available }),
    }),
  },
  records: {
    list: () => apiRequest("/api/records"),
  },
  invoices: {
    list: () => apiRequest("/api/billing"),
  },
};
