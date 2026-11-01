const assert = require("node:assert/strict");
const { readFileSync } = require("node:fs");
const test = require("node:test");
const vm = require("node:vm");

const source = readFileSync(
  require("node:path").join(__dirname, "../../src/main/resources/scripts/scroll-into-viewport.js"),
  "utf8",
);

function element(rect, parentElement = null, attributes = {}, style = {}) {
  return {
    parentElement,
    style: { display: "block", visibility: "visible", opacity: "1", ...style },
    getBoundingClientRect: () => rect,
    getAttribute: (name) => attributes[name] ?? null,
    scrolls: [],
    scrollIntoView(options) { this.scrolls.push(options); },
  };
}

function scroll(target, force = false) {
  vm.runInNewContext(`(function () { ${source} }).apply(null, args)`, {
    args: [target, force], innerWidth: 1920, innerHeight: 1080,
    getComputedStyle: (node) => node.style,
  });
}

test("reveal an action clipped by a table even inside the browser viewport", () => {
  const table = element({ left: 49, right: 1590, top: 200, bottom: 900 }, null, {}, { overflowX: "auto" });
  const action = element({ left: 5, right: 35, top: 300, bottom: 330 }, table);
  scroll(action);
  assert.equal(action.scrolls.length, 1);
  assert.equal(action.scrolls[0].inline, "center");
});

test("reveal a table action outside the viewport", () => {
  const action = element({ left: -35, right: -5, top: 300, bottom: 330 });
  scroll(action, true);
  assert.equal(action.scrolls.length, 1);
});

for (const hiddenState of ["aria-hidden", "display", "visibility", "inert"]) {
  test(`never reveal a closed form marked ${hiddenState}`, () => {
    const parent = element({ left: 2000, right: 2200, top: 100, bottom: 900 });
    if (hiddenState === "aria-hidden") parent.getAttribute = () => "true";
    if (hiddenState === "display") parent.style.display = "none";
    if (hiddenState === "visibility") parent.style.visibility = "hidden";
    if (hiddenState === "inert") parent.inert = true;
    const action = element({ left: 2050, right: 2080, top: 300, bottom: 330 }, parent);
    scroll(action, true);
    assert.equal(action.scrolls.length, 0);
  });
}

test("leave an already exposed action in place", () => {
  const action = element({ left: 100, right: 130, top: 300, bottom: 330 });
  scroll(action);
  assert.equal(action.scrolls.length, 0);
});
