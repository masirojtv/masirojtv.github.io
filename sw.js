/* Masiroj TV – Offline-Speicher.
   Videos & Bilder: einmal laden, danach aus dem Speicher der Box (schnell, spart Internet).
   Seite, Skripte, Kundendaten: zuerst Internet (damit Updates ankommen), ohne Internet aus dem Speicher. */
const MEDIA = "mtv-media-v1", PAGES = "mtv-pages-v1";

self.addEventListener("install", () => self.skipWaiting());
self.addEventListener("activate", e => e.waitUntil(self.clients.claim()));

async function media(req) {
  const url = req.url.split("?")[0];
  const cache = await caches.open(MEDIA);
  let res = await cache.match(url);
  if (!res) {
    const net = await fetch(url, { cache: "no-store" });
    if (!net.ok) return net;
    await cache.put(url, net.clone());
    res = net;
  }
  const range = req.headers.get("range");
  if (!range) return res;
  const buf = await res.arrayBuffer();
  const m = /bytes=(\d*)-(\d*)/.exec(range) || [];
  const start = m[1] ? +m[1] : 0;
  const end = m[2] ? Math.min(+m[2], buf.byteLength - 1) : buf.byteLength - 1;
  return new Response(buf.slice(start, end + 1), {
    status: 206,
    headers: {
      "Content-Type": res.headers.get("Content-Type") || "video/mp4",
      "Content-Range": `bytes ${start}-${end}/${buf.byteLength}`,
      "Content-Length": String(end - start + 1),
      "Accept-Ranges": "bytes"
    }
  });
}

async function page(req) {
  const cache = await caches.open(PAGES);
  try {
    const net = await fetch(req);
    if (net.ok) cache.put(req.url.replace(/[?&]t=\d+/, ""), net.clone());
    return net;
  } catch (e) {
    const hit = await cache.match(req.url.replace(/[?&]t=\d+/, ""));
    if (hit) return hit;
    throw e;
  }
}

self.addEventListener("fetch", e => {
  const u = new URL(e.request.url);
  if (e.request.method !== "GET" || u.origin !== location.origin) return;
  if (/\/(v|img|fonts)\//.test(u.pathname)) e.respondWith(media(e.request));
  else e.respondWith(page(e.request));
});
