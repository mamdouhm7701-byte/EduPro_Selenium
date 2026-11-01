const e = arguments[0],
  r = e.getBoundingClientRect();
let clipped = r.top < 80 || r.bottom > innerHeight - 65 ||
  r.left < 0 || r.right > innerWidth;
for (let node = e; node; node = node.parentElement) {
  const style = getComputedStyle(node);
  // Never scroll an off-canvas closed dialog into view or reveal an inert/hidden form.
  if (node.hidden || node.inert || node.getAttribute("aria-hidden") === "true" ||
      style.display === "none" || style.visibility === "hidden" ||
      style.visibility === "collapse" || Number(style.opacity) === 0) return;
  if (node === e) continue;
  const bounds = node.getBoundingClientRect();
  if (/(auto|scroll|hidden|clip)/.test(style.overflowX) &&
      (r.left < bounds.left || r.right > bounds.right)) clipped = true;
  if (/(auto|scroll|hidden|clip)/.test(style.overflowY) &&
      (r.top < bounds.top || r.bottom > bounds.bottom)) clipped = true;
}
if (arguments[1] || clipped) e.scrollIntoView({ block: "center", inline: "center" });
