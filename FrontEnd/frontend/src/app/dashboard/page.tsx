"use client";

import { useRouter } from "next/navigation";
import {useLogoutMutation, useMeQuery} from "@/src/store/authApi";

export default function DashboardPage() {
    const { data } = useMeQuery();
    const [logout] = useLogoutMutation();
    const router = useRouter();

    const doLogout = async () => {
        await logout().unwrap();
        router.push("/login");
    };

    return (
        <div>
            <h1>Welcome {data?.username}</h1>
            <button onClick={doLogout}>Logout</button>
        </div>
    );
}
