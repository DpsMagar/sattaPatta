import Sidebar from "@/src/components/admin/Sidebar";

export default function AdminLayout({ children }: { children: React.ReactNode }) {
    return (
        <div className="layout h-screen">
            <Sidebar />
            <main className="main overflow-auto">{children}</main>
        </div>
    );
}
