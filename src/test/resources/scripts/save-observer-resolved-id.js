const c = window.__eduproCapture;
const h = window.__eduproCaptureHooks;
if (
  !c || !h || c.errors.length || c.pendingWrites || c.savedIds.length !== 1 ||
  XMLHttpRequest.prototype.open !== h.open || XMLHttpRequest.prototype.send !== h.send ||
  window.fetch !== h.fetch || navigator.sendBeacon !== h.beacon
) return 0;
if (c.requests.some((r) => r.matched && !(r.status >= 200 && r.status < 500))) return 0;
return c.savedId;
