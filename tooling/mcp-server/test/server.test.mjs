import assert from "node:assert/strict";
import test from "node:test";
import { withClient } from "./client.mjs";

const names = [
  "get_accessibility_guidelines", "get_component", "get_design_tokens",
  "get_migration_guide", "get_usage_example", "list_components",
];

test("stdio server exposes the read-only MarketKit catalogue and guides", async () => {
  await withClient(async (client) => {
    const { tools } = await client.listTools();
    assert.deepEqual(tools.map(({ name }) => name).sort(), names);
    assert.ok(tools.every(({ annotations }) => annotations.readOnlyHint && !annotations.openWorldHint));

    async function call(name, args = {}) {
      const result = await client.callTool({ name, arguments: args });
      assert.ok(!result.isError, JSON.stringify(result));
      assert.deepEqual(JSON.parse(result.content[0].text), result.structuredContent);
      assert.equal(result.structuredContent.metadataVersion, 1);
      assert.equal(result.structuredContent.libraryVersion, "0.1.0");
      return result.structuredContent;
    }

    const all = await call("list_components");
    assert.equal(all.components.length, 9);
    const search = await call("list_components", { query: " BASKET  count " });
    assert.deepEqual(search.components.map(({ name }) => name), ["MkQuantityStepper", "MkBadge"]);
    assert.deepEqual((await call("list_components", { query: "no-such-component" })).components, []);

    const { component } = await call("get_component", { name: "  mkbutton " });
    assert.equal(component.importPath, "dev.marketkit.components.MkButton");
    assert.deepEqual(component.parameters.find(({ name }) => name === "variant").allowedValues,
      ["Primary", "Secondary", "Tertiary"]);
    assert.equal(component.deprecated, false);
    assert.match((await call("get_usage_example", { name: "MkButton" })).code, /^MkButton\(/);
    assert.equal((await call("get_design_tokens")).sizingDp.touchTarget, 48);
    assert.ok((await call("get_accessibility_guidelines")).guidelines.some(({ topic }) => topic === "Text scaling"));
    assert.deepEqual((await call("get_migration_guide")).changes, []);
  });
});

test("stdio server rejects unknown components and invalid arguments", async () => {
  await withClient(async (client) => {
    const unknown = await client.callTool({ name: "get_component", arguments: { name: "MkInvented" } });
    assert.equal(unknown.isError, true);
    assert.equal(unknown.structuredContent.code, "UNKNOWN_COMPONENT");

    for (const args of [{}, { name: 42 }, { name: "MkButton", path: "/private/file" }]) {
      const result = await client.callTool({ name: "get_component", arguments: args });
      assert.equal(result.isError, true);
      assert.equal(result.structuredContent, undefined);
    }
  });
});
