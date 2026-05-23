export const API_BASE = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api";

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

export const formatApiError = (payload: unknown, fallback: string) => {
    if (!payload) return fallback;
    if (typeof payload === "string") return payload || fallback;
    if (typeof payload !== "object") return fallback;

    const record = payload as Record<string, unknown>;
    if (typeof record.message === "string" && record.message.trim()) {
        return record.message;
    }

    const validationMessages = Object.values(record)
        .filter((value): value is string => typeof value === "string" && value.trim().length > 0);

    return validationMessages.length ? validationMessages.join(" ") : fallback;
};

export async function apiFetch(
    url: string,
    options: RequestInit = {}
) {
    const token = getAccessToken();
    const headers = new Headers(options.headers as HeadersInit);
    const isFormDataPayload = options.body instanceof FormData;

    if (!headers.has("Content-Type") && !isFormDataPayload) {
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

    if (res.redirected && res.url.toLowerCase().includes("/login")) {
        clearAuthAndRedirect();
        throw new Error("Unauthorized");
    }

    if (res.status === 401 || res.status === 403) {
        clearAuthAndRedirect();
        throw new Error("Unauthorized");
    }

    if (!res.ok) {
        const raw = await res.text();
        try {
            throw new Error(formatApiError(JSON.parse(raw), raw || "Request failed"));
        } catch (error) {
            if (error instanceof SyntaxError) {
                throw new Error(raw || "Request failed");
            }
            throw error;
        }
    }

    const contentType = res.headers.get("content-type")?.toLowerCase() ?? "";
    if (contentType.includes("text/html")) {
        throw new Error(
            `API returned HTML instead of JSON. Check NEXT_PUBLIC_API_URL. Current API base: ${API_BASE}`
        );
    }

    return res;
}

export async function apiJson<T>(url: string, options: RequestInit = {}): Promise<T> {
    const res = await apiFetch(url, options);
    const raw = await res.text();
    const trimmed = raw.trim();

    if (!trimmed) {
        throw new Error(`Empty response received from ${url}`);
    }

    if (trimmed.startsWith("<!DOCTYPE") || trimmed.startsWith("<html") || trimmed.startsWith("<")) {
        throw new Error(
            `Expected JSON from API but received HTML. Check NEXT_PUBLIC_API_URL and backend route for ${url}.`
        );
    }

    try {
        return JSON.parse(trimmed) as T;
    } catch {
        throw new Error(`Invalid JSON received from API route ${url}.`);
    }
}
