import { API_BASE } from "@/src/lib/api";

const API_ORIGIN = API_BASE.replace(/\/api\/?$/, "");

export const buildImageUrl = (value?: string | null, fallback: string | null = null) => {
    if (!value) return fallback;
    if (value.startsWith("http://") || value.startsWith("https://")) return value;
    if (value.startsWith("/")) return `${API_ORIGIN}${value}`;
    return `${API_ORIGIN}/images/uploads/${value}`;
};
