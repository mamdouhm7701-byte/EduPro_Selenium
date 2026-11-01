window.__eduproFilterReads = {
  endpoint: arguments[0].toLowerCase(),
  requests: [],
  events: [],
  timeOrigin: performance.timeOrigin,
};
if (!window.__eduproFilterReadsInstalled) {
  window.__eduproFilterReadsInstalled = true;
  for (const type of ["click", "keydown", "keyup", "focusin", "focusout"]) {
    document.addEventListener(type, (event) => {
      const capture = window.__eduproFilterReads;
      if (!capture || !event.target.closest?.(".content-body")) return;
      // Keep only navigation keys and control identities; never capture typed user data.
      if (event.key && !["Enter", "Tab", "Escape"].includes(event.key)) return;
      capture.events.push({type, key: event.key, tag: event.target.tagName,
        id: event.target.id, classes: String(event.target.className), at: performance.now()});
      if (capture.events.length > 100) capture.events.shift();
    }, true);
  }
  const open = XMLHttpRequest.prototype.open,
    send = XMLHttpRequest.prototype.send;
  XMLHttpRequest.prototype.open = function (method, url, ...rest) {
    this.__eduproReadMethod = method;
    this.__eduproReadUrl = url;
    return open.call(this, method, url, ...rest);
  };
  XMLHttpRequest.prototype.send = function (body) {
    const capture = window.__eduproFilterReads,
      url = new URL(this.__eduproReadUrl, location.href);
    if (
      capture &&
      String(this.__eduproReadMethod).toUpperCase() === "GET" &&
      url.pathname.toLowerCase().endsWith("/" + capture.endpoint)
    ) {
      for (const key of [...url.searchParams.keys()])
        if (/password|token|secret|authorization/i.test(key))
          url.searchParams.set(key, "[redacted]");
      const request = {
        sequence: capture.requests.length + 1,
        path: url.pathname + url.search,
        startedMs: performance.now(),
        status: 0,
      };
      capture.requests.push(request);
      this.addEventListener("loadend", () => {
        request.completedMs = performance.now();
        request.status = this.status;
      });
    }
    return send.call(this, body);
  };
}
