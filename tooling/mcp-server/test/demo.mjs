import { withClient } from "./client.mjs";

// Gather the context a coding agent needs for a themed delivery summary preview.
await withClient(async (client) => {
  const calls = [
    ["list_components", { query: "delivery summary" }],
    ["list_components", { query: "checkout" }],
    ["get_component", { name: "MkCard" }],
    ["get_usage_example", { name: "MkButton" }],
    ["get_design_tokens", {}],
    ["get_accessibility_guidelines", {}],
  ];

  for (const [name, args] of calls) {
    const result = await client.callTool({ name, arguments: args });
    if (result.isError || !result.structuredContent) throw new Error(JSON.stringify(result));
    console.log(JSON.stringify({ tool: name, arguments: args, result: result.structuredContent }, null, 2));
  }
});
