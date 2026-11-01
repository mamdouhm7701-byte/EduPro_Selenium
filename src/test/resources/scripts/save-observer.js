// No request bodies, response bodies, headers or credentials are retained.
const identity = arguments[0];
window.__eduproCapture = {
  ...identity,
  savedId: 0,
  savedIds: [],
  status: 0,
  sent: false,
  anyWriteSent: false,
  pendingWrites: 0,
  allWritesRejected: true,
  errors: [],
  requests: [],
  formEvents: [],
  initialFocus: { tag: document.activeElement?.tagName, field: document.activeElement?.name },
};

function fail(capture, stage) {
  if (capture) capture.errors.push(stage);
}
function guard(capture, stage, operation) {
  try {
    return operation();
  } catch (error) {
    fail(capture, stage);
    return null;
  }
}
function start(capture, method, url, body) {
  if (!capture || !["POST", "PUT", "PATCH", "DELETE"].includes(method))
    return null;
  // Mark the write BEFORE any parsing that might fail.
  capture.anyWriteSent = true;
  capture.pendingWrites++;
  const request = { method, path: "", matched: false, status: 0 };
  capture.requests.push(request);
  guard(capture, "request-identification", () => {
    request.path = new URL(url, location.href).pathname;
    const endpoint = "/" + capture.endpoint.toLowerCase();
    const path = request.path.toLowerCase();
    if (!(path.endsWith(endpoint) || path.includes(endpoint + "/"))) return;
    const payload = JSON.parse(body);
    const raw = capture.field.startsWith("/")
      ? capture.field
          .slice(1)
          .split("/")
          .reduce((value, key) => value?.[key], payload)
      : payload[capture.field];
    const value = String(raw ?? "");
    request.matched =
      capture.exact !== undefined
        ? value === capture.exact
        : value.startsWith(capture.prefix);
    if (request.matched) capture.sent = true;
  });
  return request;
}
function finish(capture, request, status, responseText) {
  if (!request) return;
  request.status = status;
  capture.pendingWrites--;
  if (status < 400 || status >= 500 || !request.matched)
    capture.allWritesRejected = false;
  if (!request.matched) return;
  capture.status = status;
  if (status >= 200 && status < 300) {
    guard(capture, "response-identification", () => {
      const response = JSON.parse(responseText);
      const id = Number(
        typeof response === "number" || typeof response === "string"
          ? response
          : response.id || response.data?.id || 0,
      );
      if (!Number.isInteger(id) || id <= 0) throw new Error("Missing owned id");
      if (!capture.savedIds.includes(id)) capture.savedIds.push(id);
      if (capture.savedIds.length > 1) {
        capture.savedId = 0;
        fail(capture, "multiple-owned-records");
      } else capture.savedId = id;
    });
  }
}
if (!window.__eduproCaptureHooks) {
  try {
    const originalOpen = XMLHttpRequest.prototype.open;
    const originalSend = XMLHttpRequest.prototype.send;
    const originalFetch = window.fetch;
    const originalBeacon = navigator.sendBeacon;
    const open = function (method, url, ...rest) {
      this.__eduproMethod = String(method).toUpperCase();
      this.__eduproUrl = url;
      return originalOpen.call(this, method, url, ...rest);
    };
    const send = function (body) {
      const capture = window.__eduproCapture;
      const request = start(
        capture,
        this.__eduproMethod,
        this.__eduproUrl,
        body,
      );
      if (request)
        this.addEventListener(
          "loadend",
          () => {
            guard(capture, "xhr-response", () =>
              finish(capture, request, this.status, this.responseText),
            );
          },
          { once: true },
        );
      try {
        return originalSend.call(this, body);
      } catch (error) {
        fail(capture, "xhr-send");
        throw error;
      }
    };
    const fetch =
      originalFetch &&
      function (input, options = {}) {
        const capture = window.__eduproCapture;
        const method = String(
          options.method || input?.method || "GET",
        ).toUpperCase();
        const request = start(
          capture,
          method,
          input?.url || input,
          options.body,
        );
        let responsePromise;
        try {
          responsePromise = originalFetch.call(this, input, options);
        } catch (error) {
          fail(capture, "fetch-send");
          throw error;
        }
        return responsePromise.then(
          (response) => {
            if (request) {
              // Observe a clone without consuming or delaying the application's response.
              try {
                response
                  .clone()
                  .text()
                  .then(
                    (text) =>
                      guard(capture, "fetch-response", () =>
                        finish(capture, request, response.status, text),
                      ),
                    () => fail(capture, "fetch-body"),
                  );
              } catch (error) {
                fail(capture, "fetch-clone");
              }
            }
            return response;
          },
          (error) => {
            fail(capture, "fetch-network");
            throw error;
          },
        );
      };
    const beacon =
      originalBeacon &&
      function (...args) {
        fail(window.__eduproCapture, "untracked-beacon");
        return originalBeacon.apply(this, args);
      };
    XMLHttpRequest.prototype.open = open;
    XMLHttpRequest.prototype.send = send;
    if (originalFetch) window.fetch = fetch;
    if (originalBeacon) navigator.sendBeacon = beacon;
    for (const type of ["mousedown", "mouseup", "click", "submit", "invalid"]) {
      document.addEventListener(
        type,
        (event) => {
          const capture = window.__eduproCapture;
          guard(capture, "form-event", () => {
            if (!capture) return;
            if (["mousedown", "mouseup", "click"].includes(type)) {
              const button = event.target.closest?.(
                'button[data-action-type="save"]',
              );
              if (button)
                capture.formEvents.push({
                  type: "save-" + type,
                  disabled: button.disabled,
                });
              else if (type === "click" && event.target.closest?.("form"))
                capture.formEvents.push({ type: "form-click", tag: event.target.tagName });
            } else if (type === "submit")
              capture.formEvents.push({ type: "form-submit" });
            else
              capture.formEvents.push({
                type: "native-invalid",
                field: event.target.name || event.target.id,
              });
          });
        },
        true,
      );
    }
    // Only mark installation complete once all hooks are installed.
    window.__eduproCaptureHooks = { open, send, fetch, beacon };
  } catch (error) {
    fail(window.__eduproCapture, "installation");
  }
}
