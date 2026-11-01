const { test } = require("node:test");
const assert = require("node:assert/strict");
const vm = require("node:vm");
const fs = require("node:fs");
const path = require("node:path");
const source = (name) =>
  fs.readFileSync(
    path.join(__dirname, "../../src/test/resources/scripts", name),
    "utf8",
  );
function setup(fetchImplementation) {
  class Xhr {
    open() {}
    send() {}
    addEventListener(event, callback) {
      this[event] = callback;
    }
    complete(status, text = "") {
      this.status = status;
      this.responseText = text;
      this.loadend();
    }
  }
  const context = vm.createContext({
    XMLHttpRequest: Xhr,
    fetch: fetchImplementation,
    URL,
    location: { href: "https://example.test" },
    document: { addEventListener() {} },
    navigator: {},
    arguments: [{ endpoint: "Items", field: "name", prefix: "OWN_" }],
  });
  context.window = context;
  vm.runInContext(source("save-observer.js"), context);
  return {
    context,
    xhr: Xhr,
    unwritten: () =>
      vm.runInContext(
        "(function(){" + source("save-observer-unwritten.js") + "})()",
        context,
      ),
  };
}
test("healthy observer without writes", () =>
  assert.equal(setup().unwritten(), true));
test("two owned successful creates preserve ambiguity instead of overwriting the id", () => {
  const s = setup();
  for (const id of [41, 42]) {
    const x = new s.xhr();
    x.open("POST", "/api/Items");
    x.send('{"name":"OWN_A"}');
    x.complete(200, JSON.stringify({id}));
  }
  assert.equal(s.context.__eduproCapture.savedId, 0);
  assert.equal(s.context.__eduproCapture.savedIds.length, 2);
  assert.ok(s.context.__eduproCapture.errors.includes("multiple-owned-records"));
  assert.equal(s.unwritten(), false);
});
for (const [label, body, status, response, expected] of [
  ["owned rejection", '{"name":"OWN_A"}', 400, "", true],
  ["pending success", '{"name":"OWN_A"}', 200, '{"id":12}', false],
  ["server failure", '{"name":"OWN_A"}', 500, "", false],
  ["network failure", '{"name":"OWN_A"}', 0, "", false],
  ["bad request JSON", "not-json", 400, "", false],
  ["unrelated rejection", '{"name":"OTHER"}', 400, "", false],
  ["malformed success", '{"name":"OWN_A"}', 200, "bad-json", false],
])
  test(label, () => {
    const s = setup(),
      x = new s.xhr();
    x.open("POST", "/api/Items");
    x.send(body);
    assert.equal(s.unwritten(), false);
    x.complete(status, response);
    assert.equal(s.unwritten(), expected);
  });
test("replaced hook retains journal", () => {
  const s = setup();
  s.context.XMLHttpRequest.prototype.send = () => {};
  assert.equal(s.unwritten(), false);
});
test("missing capture retains journal", () => {
  const s = setup();
  vm.runInContext("window.__eduproCapture = null", s.context);
  assert.equal(s.unwritten(), false);
});
test("installation failure retains journal", () => {
  const s = setup();
  vm.runInContext("window.__eduproCaptureHooks = null", s.context);
  assert.equal(s.unwritten(), false);
});

test("fetch owned rejection is captured", async () => {
  const s = setup(async () => ({
    status: 422,
    clone: () => ({ text: async () => "{}" }),
  }));
  await s.context.fetch("/api/Items", {
    method: "POST",
    body: '{"name":"OWN_A"}',
  });
  await new Promise((resolve) => setImmediate(resolve));
  assert.equal(s.unwritten(), true);
  assert.equal(s.context.__eduproCapture.status, 422);
});
test("fetch network failure retains evidence", async () => {
  const s = setup(async () => {
    throw new Error("offline");
  });
  await assert.rejects(
    s.context.fetch("/api/Items", { method: "POST", body: '{"name":"OWN_A"}' }),
  );
  assert.equal(s.unwritten(), false);
});
test("fetch response parse failure retains evidence", async () => {
  const s = setup(async () => ({
    status: 200,
    clone: () => ({ text: async () => "invalid" }),
  }));
  await s.context.fetch("/api/Items", {
    method: "POST",
    body: '{"name":"OWN_A"}',
  });
  await new Promise((resolve) => setImmediate(resolve));
  assert.equal(s.unwritten(), false);
  assert.equal(s.context.__eduproCapture.errors.length, 1);
});

for (const [label, status, response, expected] of [
  ["same id", 200, '{"id":41}', 41],
  ["malformed success", 200, 'bad-json', 0],
  ["server failure", 500, '{}', 0],
  ["second id", 200, '{"id":42}', 0],
]) test("resolved id accounts for " + label, () => {
  const s = setup();
  const first = new s.xhr();
  first.open("POST", "/api/Items"); first.send('{"name":"OWN_A"}');
  first.complete(200, '{"id":41}');
  const second = new s.xhr();
  second.open("POST", "/api/Items"); second.send('{"name":"OWN_A"}');
  const resolved = () => vm.runInContext("(function(){" + source("save-observer-resolved-id.js") + "})()", s.context);
  assert.equal(resolved(), 0);
  second.complete(status, response);
  assert.equal(resolved(), expected);
});
