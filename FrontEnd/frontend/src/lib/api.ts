const API_BASE = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8083/api";

const getAccessToken = () =>
    typeof window !== "undefined" ? localStorage.getItem("sp_admin_access") : null;

const clearAuthAndRedirect = () => {
    if (typeof window === "undefined") return;
    localStorage.removeItem("sp_admin_access");
    localStorage.removeItem("sp_admin_refresh");
    window.location.href = "/login";
};

export async function apiFetch(
    url: string,
    options: RequestInit = {}
) {
    const token = getAccessToken();
    const headers = new Headers(options.headers as HeadersInit);

    if (!headers.has("Content-Type")) {
        headers.set("Content-Type", "application/json");
    }

    if (token) {
        headers.set("Authorization", `Bearer ${token}`);
    }

    const res = await fetch(
        `${API_BASE}${url}`,
        {
            ...options,
            credentials: "omit",
            headers,
        }
    );

    if (res.status === 401 || res.status === 403) {
        clearAuthAndRedirect();
        throw new Error("Unauthorized");
    }

    if (!res.ok) {
        const message = await res.text();
        throw new Error(message || "Request failed");
    }

    return res;
}
