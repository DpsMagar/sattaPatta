"use client";

import { Suspense, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { API_BASE, formatApiError } from "@/src/lib/api";

const onlyPhoneDigits = (value: string) => value.replace(/\D/g, "").slice(0, 10);

function LoginForm() {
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
            const payload = await res.json().catch(() => null);
            if (!res.ok) {
                if (res.status === 403) {
                    throw new Error(formatApiError(payload, "User is not authorized to access the admin portal"));
                }
                throw new Error(formatApiError(payload, "Login failed"));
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
        <div className="admin-auth-shell">
            <main className="admin-auth-main">
                <section className="admin-auth-card">
                    <div className="admin-auth-card-head">
                        <h2>Sign in</h2>
                    </div>

                    {error && <div className="notice-error">{error}</div>}

                    <form className="admin-auth-form" onSubmit={handleLogin}>
                        <div className="admin-auth-field">
                            <label htmlFor="phone">Phone number<span className="required-star">*</span></label>
                            <input
                                id="phone"
                                type="tel"
                                inputMode="numeric"
                                maxLength={10}
                                pattern="^(98|97|96)[0-9]{8}$"
                                title="Enter a valid 10-digit phone number"
                                placeholder="98XXXXXXXX"
                                value={phone}
                                onChange={(e) => setPhone(onlyPhoneDigits(e.target.value))}
                                required
                            />
                        </div>

                        <div className="admin-auth-field">
                            <label htmlFor="password">Password<span className="required-star">*</span></label>
                            <input
                                id="password"
                                type="password"
                                placeholder="Enter password"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                required
                            />
                        </div>

                        <button className="admin-auth-submit" type="submit" disabled={loading}>
                            {loading ? "Signing in..." : "Enter dashboard"}
                        </button>
                    </form>

                    {/*<div className="admin-auth-meta">*/}
                    {/*    <Link className="admin-auth-link" href="/register">*/}
                    {/*        Register*/}
                    {/*    </Link>*/}
                    {/*</div>*/}
                </section>
            </main>
        </div>
    );
}

export default function LoginPage() {
    return (
        <Suspense fallback={<div className="auth-wait">Loading...</div>}>
            <LoginForm />
        </Suspense>
    );
}
