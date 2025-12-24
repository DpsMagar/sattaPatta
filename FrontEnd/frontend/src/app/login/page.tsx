"use client";

import { useRouter } from "next/navigation";
import { useState } from "react";
import {useLoginMutation} from "@/src/store/authApi";

export default function LoginPage() {
    const [login, { isLoading }] = useLoginMutation();
    const router = useRouter();
    const [phone, setPhone] = useState("");
    const [password, setPassword] = useState("");

    const submit = async (e: React.FormEvent) => {
        e.preventDefault();
        await login({ phone, password }).unwrap();
        router.push("/dashboard");
    };

    return (
        <form onSubmit={submit}>
            <input placeholder="Phone" onChange={(e) => setPhone(e.target.value)} />
            <input type="password" placeholder="Password" onChange={(e) => setPassword(e.target.value)} />
            <button disabled={isLoading}>Login</button>
        </form>
    );
}
