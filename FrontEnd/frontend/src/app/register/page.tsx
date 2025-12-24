"use client";

import { useRouter } from "next/navigation";
import React, { useState } from "react";
import {useRegisterMutation} from "@/src/store/authApi";

export default function RegisterPage() {
    const [register] = useRegisterMutation();
    const router = useRouter();
    const [form, setForm] = useState({
        username: "",
        phone: "",
        password: "",
        confirmPassword: "",
    });

    const submit = async (e: React.FormEvent) => {
        e.preventDefault();
        await register(form).unwrap();
        router.push("/login");
    };

    return (
        <form onSubmit={submit}>
            {Object.keys(form).map((k) => (
                <input key={k} placeholder={k} onChange={(e) =>
                    setForm({ ...form, [k]: e.target.value })
                } />
            ))}
            <button>Register</button>
        </form>
    );
}
