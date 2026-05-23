"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { API_BASE, formatApiError } from "@/src/lib/api";

const onlyPhoneDigits = (value: string) => value.replace(/\D/g, "").slice(0, 10);

export default function RegisterPage() {
    const router = useRouter();
    const [username, setUsername] = useState("");
    const [email, setEmail] = useState("");
    const [phone, setPhone] = useState("");
    const [password, setPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");
    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(false);

    const handleRegister = async (e: React.FormEvent) => {
        e.preventDefault();
        setError(null);

        if (password !== confirmPassword) {
            setError("Passwords do not match.");
            return;
        }

        setLoading(true);

        try {
            const res = await fetch(`${API_BASE}/auth/register`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                credentials: "include",
                body: JSON.stringify({ username, email, phone, password, confirmPassword }),
            });

            const payload = await res.json().catch(() => null);
            if (!res.ok) {
                throw new Error(formatApiError(payload, "Registration failed"));
            }

            router.push("/login");
        } catch (err) {
            if (err instanceof Error) {
                setError(err.message);
            } else {
                setError("Registration failed");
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
                        <h2>Register</h2>
                    </div>

                    {error && <div className="notice-error">{error}</div>}

                    <form className="admin-auth-form" onSubmit={handleRegister}>
                        <div className="admin-auth-grid">
                            <div className="admin-auth-field">
                                <label htmlFor="username">Username<span className="required-star">*</span></label>
                                <input
                                    id="username"
                                    placeholder="Operator name"
                                    value={username}
                                    onChange={(e) => setUsername(e.target.value)}
                                    minLength={3}
                                    maxLength={20}
                                    required
                                />
                            </div>

                            <div className="admin-auth-field">
                                <label htmlFor="email">Email<span className="required-star">*</span></label>
                                <input
                                    id="email"
                                    type="email"
                                    placeholder="operator@example.com"
                                    value={email}
                                    onChange={(e) => setEmail(e.target.value)}
                                    maxLength={120}
                                    required
                                />
                            </div>
                        </div>

                        <div className="admin-auth-grid">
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
                                    placeholder="Create password"
                                    value={password}
                                    onChange={(e) => setPassword(e.target.value)}
                                    minLength={8}
                                    pattern="^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d).+$"
                                    title="Password must contain uppercase, lowercase, and number"
                                    required
                                />
                            </div>
                        </div>

                        <div className="admin-auth-grid">
                            <div className="admin-auth-field">
                                <label htmlFor="confirmPassword">Confirm password<span className="required-star">*</span></label>
                                <input
                                    id="confirmPassword"
                                    type="password"
                                    placeholder="Repeat password"
                                    value={confirmPassword}
                                    onChange={(e) => setConfirmPassword(e.target.value)}
                                    required
                                />
                            </div>
                        </div>

                        <button className="admin-auth-submit" type="submit" disabled={loading}>
                            {loading ? "Creating account..." : "Create account"}
                        </button>
                    </form>

                    <div className="admin-auth-meta">
                        <Link className="admin-auth-link" href="/login">
                            Sign in
                        </Link>
                    </div>
                </section>
            </main>
        </div>
    );
}
