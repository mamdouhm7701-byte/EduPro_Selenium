return JSON.stringify(
  Array.from(document.querySelectorAll(".content-body tbody tr"))
    .filter((r) => r.textContent.includes("EDUPRO_AUTO_"))
    .map((r) => ({
      actions: Array.from(r.querySelectorAll("button,svg")).map((e) => ({
        tag: e.tagName,
        id: e.id,
        action: e.getAttribute("data-action-type"),
        classes: e.getAttribute("class"),
        shown: !!e.getClientRects().length,
        rect: JSON.stringify(e.getBoundingClientRect().toJSON()),
      })),
    })),
);
