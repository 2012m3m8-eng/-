/* Service worker: app shell offline + latest store-data.json */
var CACHE = "store-shell-1796219073504";
var SHELL = ["./store.html", "./app.html", "./manifest.webmanifest", "./app.webmanifest", "./icon-192.png", "./icon-512.png", "./icon-maskable-512.png"];
self.addEventListener("install", function(e){
  e.waitUntil(caches.open(CACHE).then(function(c){ return c.addAll(SHELL); })["catch"](function(){}));
  self.skipWaiting();
});
self.addEventListener("activate", function(e){
  e.waitUntil(caches.keys().then(function(keys){
    return Promise.all(keys.filter(function(k){ return k !== CACHE; }).map(function(k){ return caches["delete"](k); }));
  }).then(function(){ return self.clients.claim(); }));
});
self.addEventListener("fetch", function(e){
  var req = e.request;
  if(req.method !== "GET") return;
  var url = new URL(req.url);
  if(url.origin !== self.location.origin) return;
  var key = url.origin + url.pathname;
  var fresh = req.mode === "navigate" || /\.(html|json)$/.test(url.pathname);
  if(fresh){
    e.respondWith(fetch(req).then(function(res){
      if(res && res.ok){ var copy = res.clone(); caches.open(CACHE).then(function(c){ c.put(key, copy); }); }
      return res;
    })["catch"](function(){
      return caches.match(key).then(function(r){ return r || caches.match(/\/app\.html$/.test(url.pathname) ? "./app.html" : "./store.html"); });
    }));
    return;
  }
  e.respondWith(caches.match(key).then(function(r){ return r || fetch(req); }));
});
