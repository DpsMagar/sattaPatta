import { NextResponse } from "next/server";
import type { NextRequest } from "next/server";

const PROTECTED_PATHS = ["/dashboard", "/admin"];

export function middleware(req: NextRequest) {
    const accessToken = req.cookies.get("access_token");
    const sessionFlag = req.cookies.get("sp_admin_session");
    const { pathname } = req.nextUrl;

    const requiresAuth = PROTECTED_PATHS.some(
        (path) => pathname === path || pathname.startsWith(`${path}/`)
    );

    if (!accessToken && !sessionFlag && requiresAuth) {
        const loginUrl = new URL("/login", req.url);
        loginUrl.searchParams.set("redirect", pathname);
        return NextResponse.redirect(loginUrl);
    }

    return NextResponse.next();
}

export const config = {
    matcher: ["/dashboard", "/dashboard/:path*", "/admin", "/admin/:path*"],
};
