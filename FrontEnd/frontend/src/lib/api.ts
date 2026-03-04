export const API_BASE = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8081/api";

const readCookie = (name: string) => {
    if (typeof document === "undefined") return null;
    const match = document.cookie.match(new RegExp(`(?:^|; )${name}=([^;]*)`));
    return match ? decodeURIComponent(match[1]) : null;
};

const syncProfileFromToken = (token: string) => {
    if (typeof window === "undefined") return;
    try {
        const [, payload] = token.split(".");
        if (!payload) return;
        const decoded = JSON.parse(atob(payload.replace(/-/g, "+").replace(/_/g, "/")));
        if (decoded.role && !localStorage.getItem("sp_admin_role")) {
            localStorage.setItem("sp_admin_role", decoded.role);
        }
        if (!localStorage.getItem("sp_admin_username")) {
            const username = decoded.username ?? decoded.sub ?? "";
            if (username) {
                localStorage.setItem("sp_admin_username", username);
            }
        }
    } catch {
        // ignore malformed tokens
    }
};

const getAccessToken = () => {
    if (typeof window === "undefined") return null;
    const fromStorage = localStorage.getItem("sp_admin_access");
    if (fromStorage) {
        syncProfileFromToken(fromStorage);
        return fromStorage;
    }
    const fromCookie = readCookie("access_token");
    if (fromCookie) {
        localStorage.setItem("sp_admin_access", fromCookie);
        syncProfileFromToken(fromCookie);
        return fromCookie;
    }
    return null;
};

const clearAuthAndRedirect = () => {
    if (typeof window === "undefined") return;
    localStorage.removeItem("sp_admin_access");
    localStorage.removeItem("sp_admin_refresh");
    localStorage.removeItem("sp_admin_role");
    localStorage.removeItem("sp_admin_username");
    document.cookie = "access_token=; Max-Age=0; path=/;";
    document.cookie = "refresh_token=; Max-Age=0; path=/api/auth/refresh;";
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
            credentials: "include",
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
