const CACHE_NAME = "sattapatta-cache-v4";
const APP_SHELL = [
    "/",
    "/manifest.json",
    "/css/util.css",
    "/css/main.css",
    "/js/main.js",
    "/images/icons/logo-01.png",
    "/images/icons/favicon.png",
    "/icons/apple-touch-icon.png",
    "/icons/icon-192.png",
    "/icons/icon-512.png"
];
const STATIC_PATHS = [
    "/css/",
    "/fonts/",
    "/icons/",
    "/images/",
    "/js/",
    "/vendor/"
];

self.addEventListener("install", (event) => {
    event.waitUntil(
        caches.open(CACHE_NAME)
            .then((cache) => Promise.all(
                APP_SHELL.map((url) => fetch(url).then((response) => {
                    if (!response.ok) {
                        throw new Error("Failed to cache " + url);
                    }
                    return cache.put(url, response);
                }))
            ))
            .then(() => self.skipWaiting())
    );
});

self.addEventListener("activate", (event) => {
    event.waitUntil(
        caches.keys()
            .then((names) => Promise.all(names.filter((name) => name !== CACHE_NAME).map((name) => caches.delete(name))))
            .then(() => self.clients.claim())
    );
});

self.addEventListener("fetch", (event) => {
    if (event.request.method !== "GET") return;

    const requestUrl = new URL(event.request.url);
    if (requestUrl.origin !== self.location.origin) return;

    if (event.request.mode === "navigate") {
        event.respondWith(
            fetch(event.request).catch(() => caches.match("/"))
        );
        return;
    }

    const isStaticAsset = STATIC_PATHS.some((path) => requestUrl.pathname.startsWith(path));
    if (!isStaticAsset && requestUrl.pathname !== "/manifest.json") return;

    event.respondWith(
        caches.match(event.request).then((cached) => {
            return cached || fetch(event.request).then((response) => {
                if (!response.ok) {
                    return response;
                }
                const copy = response.clone();
                caches.open(CACHE_NAME).then((cache) => cache.put(event.request, copy));
                return response;
            });
        })
    );
});
