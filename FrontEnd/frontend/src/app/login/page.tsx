"use client";

import { useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { API_BASE } from "@/src/lib/api";

export default function LoginPage() {
    const router = useRouter();
    const params = useSearchParams();
    const [phone, setPhone] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(false);

    const handleLogin = async (e: React.FormEvent) => {
        e.preventDefault();
        setError(null);
        setLoading(true);

        try {
            const res = await fetch(`${API_BASE}/auth/admin/login`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                credentials: "include",
                body: JSON.stringify({ phone, password }),
            });
            const payload = await res.json();
            if (!res.ok) {
                if (res.status === 403) {
                    throw new Error(payload?.message || "User is not authorized to access the admin portal");
                }
                throw new Error(payload?.message || "Login failed");
            }
            if (typeof window !== "undefined") {
                localStorage.setItem("sp_admin_access", payload.accessToken);
                localStorage.setItem("sp_admin_refresh", payload.refreshToken ?? "");
                localStorage.setItem("sp_admin_role", payload.role ?? "");
                localStorage.setItem("sp_admin_username", payload.username ?? "");
                document.cookie = `access_token=${payload.accessToken}; path=/; sameSite=Lax`;
                if (payload.refreshToken) {
                    document.cookie = `refresh_token=${payload.refreshToken}; path=/api/auth/refresh; sameSite=Lax`;
                }
            }
            const redirect = params.get("redirect") ?? "/admin";
            router.push(redirect);
        } catch (err) {
            if (err instanceof Error) {
                setError(err.message);
            } else {
                setError("Login failed");
            }
        } finally {
            setLoading(false);
        }
    };

    return (
        <div style={{
            minHeight: "100vh",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            background: "#080c1a",
            padding: "1rem"
        }}>
            <div style={{
                width: "100%",
                maxWidth: 420,
                background: "#10172a",
                borderRadius: "24px",
                border: "1px solid rgba(255,255,255,0.08)",
                padding: "2.5rem",
                boxShadow: "0 20px 60px rgba(0,0,0,0.45)"
            }}>
                <div style={{ marginBottom: "2rem", textAlign: "center" }}>
                    <p style={{ color: "#9ba7c7", fontSize: 14, letterSpacing: 2 }}>ADMIN PORTAL</p>
                    <h1 style={{ color: "#fff", fontSize: 28, marginTop: 8 }}>Sign in</h1>
                    <p style={{ color: "#9ba7c7", fontSize: 14, marginTop: 8 }}>
                        Use your operator credentials to access the control center.
                    </p>
                </div>

                {error && (
                    <div style={{
                        marginBottom: "1.25rem",
                        background: "rgba(239,68,68,0.12)",
                        color: "#fecaca",
                        border: "1px solid rgba(248,113,113,0.4)",
                        padding: "0.75rem 1rem",
                        borderRadius: "12px",
                        fontSize: 14
                    }}>
                        {error}
                    </div>
                )}

                <form onSubmit={handleLogin} style={{ display: "flex", flexDirection: "column", gap: "1.25rem" }}>
                    <div>
                        <label htmlFor="phone" style={{ display: "block", marginBottom: 8, color: "#cbd5f5", fontSize: 14 }}>
                            Phone number
                        </label>
                        <input
                            id="phone"
                            placeholder="98XXXXXXXX"
                            value={phone}
                            onChange={(e) => setPhone(e.target.value)}
                            required
                            style={{
                                width: "100%",
                                background: "#0b1120",
                                border: "1px solid rgba(255,255,255,0.08)",
                                borderRadius: "14px",
                                padding: "0.9rem 1rem",
                                color: "#e2e8f0",
                                fontSize: 15
                            }}
                        />
                    </div>

                    <div>
                        <label htmlFor="password" style={{ display: "block", marginBottom: 8, color: "#cbd5f5", fontSize: 14 }}>
                            Password
                        </label>
                        <input
                            id="password"
                            type="password"
                            placeholder="******"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            required
                            style={{
                                width: "100%",
                                background: "#0b1120",
                                border: "1px solid rgba(255,255,255,0.08)",
                                borderRadius: "14px",
                                padding: "0.9rem 1rem",
                                color: "#e2e8f0",
                                fontSize: 15
                            }}
                        />
                    </div>

                    <button
                        type="submit"
                        disabled={loading}
                        style={{
                            width: "100%",
                            background: "linear-gradient(135deg,#38bdf8,#6366f1)",
                            color: "#fff",
                            border: "none",
                            borderRadius: "14px",
                            padding: "0.95rem 1rem",
                            fontSize: 16,
                            fontWeight: 600,
                            cursor: loading ? "not-allowed" : "pointer",
                            opacity: loading ? 0.7 : 1,
                            boxShadow: "0 10px 30px rgba(56,189,248,0.35)"
                        }}
                    >
                        {loading ? "Signing in..." : "Login"}
                    </button>
                </form>
            </div>
        </div>
    );
}
