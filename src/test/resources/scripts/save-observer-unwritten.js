const capture = window.__eduproCapture;
const hooks = window.__eduproCaptureHooks;
const healthy =
  capture &&
  hooks &&
  capture.errors.length === 0 &&
  XMLHttpRequest.prototype.open === hooks.open &&
  XMLHttpRequest.prototype.send === hooks.send &&
  window.fetch === hooks.fetch &&
  navigator.sendBeacon === hooks.beacon;
// Missing/replaced hooks, parsing failures, pending requests and ambiguous HTTP outcomes
// retain the recovery journal. A rejected UNRELATED request is not owned-save evidence.
return (
  !!healthy &&
  capture.pendingWrites === 0 &&
  (!capture.anyWriteSent || (capture.sent && capture.allWritesRejected))
);
