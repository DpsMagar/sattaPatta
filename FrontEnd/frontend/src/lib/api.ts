const API_BASE = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8083/api";

export async function apiFetch(
    url: string,
    options: RequestInit = {}
) {
    const res = await fetch(
        `${API_BASE}${url}`,
        {
            ...options,
            credentials: "include",
            headers: {
                "Content-Type": "application/json",
                ...(options.headers || {}),
            },
        }
    );

    if (res.status === 401 || res.status === 403) {
        if (typeof window !== "undefined") {
            window.location.href = "/login";
        }
        throw new Error("Unauthorized");
    }

    if (!res.ok) {
        const message = await res.text();
        throw new Error(message || "Request failed");
    }

    return res;
}
