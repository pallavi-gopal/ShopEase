
const CACHE_NAME = "shopease-v3";
const CACHE_PREFIX = "shopease-";

const APP_FILES = [
    "/",
    "/index.html",
    "/manifest.json",
    "/images/icon-192.png",
    "/images/icon-512.png"
];

// INSTALL SERVICE WORKER
self.addEventListener("install", event => {
    event.waitUntil(
        (async () => {
            const cache = await caches.open(CACHE_NAME);
            await cache.addAll(APP_FILES);
            await self.skipWaiting();
        })()
    );
});

// ACTIVATE SERVICE WORKER
self.addEventListener("activate", event => {
    event.waitUntil(
        (async () => {
            const cacheNames = await caches.keys();

            await Promise.all(
                cacheNames
                    .filter(name =>
                        name.startsWith(CACHE_PREFIX) &&
                        name !== CACHE_NAME
                    )
                    .map(name => caches.delete(name))
            );

            await self.clients.claim();
        })()
    );
});

// HANDLE REQUESTS
self.addEventListener("fetch", event => {

    const request = event.request;

    if (request.method !== "GET") {
        return;
    }

    const requestUrl = new URL(request.url);

    // Only handle ShopEase requests
    if (requestUrl.origin !== self.location.origin) {
        return;
    }

    // NETWORK FIRST FOR PAGE NAVIGATION
    if (request.mode === "navigate") {

        event.respondWith(
            (async () => {
                try {
                    const response = await fetch(request);

                    if (response.ok) {
                        const cache = await caches.open(CACHE_NAME);
                        await cache.put(request, response.clone());
                    }

                    return response;

                } catch (error) {

                    const cached = await caches.match(request);

                    return cached ||
                        await caches.match("/index.html") ||
                        Response.error();
                }
            })()
        );

        return;
    }

    // CACHE STATIC CSS, JS, IMAGES AND FONTS
    if (["style", "script", "image", "font"].includes(request.destination)) {

        event.respondWith(
            (async () => {

                const cached = await caches.match(request);

                try {
                    const response = await fetch(request);

                    if (response.ok) {
                        const cache = await caches.open(CACHE_NAME);
                        await cache.put(request, response.clone());
                    }

                    return response;

                } catch (error) {
                    return cached || Response.error();
                }

            })()
        );
    }
});
