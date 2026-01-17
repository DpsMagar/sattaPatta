import Sidebar from "@/src/components/admin/Sidebar";

export default function AdminLayout({ children }: { children: React.ReactNode }) {
    return (
        <div className="layout">
            <Sidebar />
            <main className="main">{children}</main>
        </div>
    );
}
