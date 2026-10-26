return JSON.stringify({
  messages: Array.from(
    document.querySelectorAll(
      ".content-body .invalid-feedback,.content-body .text-danger,.content-body [aria-invalid=true]",
    ),
  ).map((e) => ({
    tag: e.tagName,
    name: e.getAttribute("name"),
    text: e.textContent,
    shown: !!e.getClientRects().length,
  })),
  searches: Array.from(document.querySelectorAll("input[placeholder]"))
    .filter((e) => /بحث|Search/.test(e.placeholder))
    .map((e) => ({
      placeholder: e.placeholder,
      value: e.value,
      shown: !!e.getClientRects().length,
    })),
  save: window.__eduproCapture || null,
  feedback: window.__eduproFeedback || null,
});
