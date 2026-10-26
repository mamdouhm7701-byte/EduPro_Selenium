const e = arguments[0],
  r = e.getBoundingClientRect();
if (
  arguments[1] ||
  r.top < 80 ||
  r.bottom > innerHeight - 65 ||
  r.left < 0 ||
  r.right > innerWidth
)
  e.scrollIntoView({ block: "center", inline: "center" });
