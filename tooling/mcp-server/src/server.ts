import { McpServer } from "@modelcontextprotocol/server";
import { serveStdio } from "@modelcontextprotocol/server/stdio";
import { z } from "zod";
import { components, findComponents } from "./components.js";
import { accessibility, designTokens, libraryVersion, metadataVersion, migration } from "./guidance.js";

const annotations = { readOnlyHint: true, destructiveHint: false, idempotentHint: true, openWorldHint: false };
const emptyInput = z.strictObject({});
const componentInput = z.strictObject({
  name: z.string().trim().min(1).max(100).describe("A MarketKit composable name from list_components"),
});

function response(data: Record<string, unknown>, isError = false) {
  const structuredContent = { metadataVersion, libraryVersion, ...data };
  return {
    structuredContent,
    content: [{ type: "text" as const, text: JSON.stringify(structuredContent, null, 2) }],
    ...(isError ? { isError } : {}),
  };
}

function componentByName(name: string) {
  return components.find((component) => component.name.toLowerCase() === name.toLowerCase());
}

function unknownComponent(name: string) {
  return response({ code: "UNKNOWN_COMPONENT", message: `Unknown component "${name}". Call list_components to discover available names.` }, true);
}

serveStdio(() => {
  const server = new McpServer({ name: "marketkit", version: libraryVersion });
  server.registerTool("list_components", {
    description: "Find approved MarketKit Compose components by name or use case. Omit query to list all components.",
    inputSchema: z.strictObject({ query: z.string().trim().max(200).optional() }),
    annotations,
  }, ({ query = "" }) => response({
    components: findComponents(query).map(({ name, importPath, category, description, deprecated }) => ({
      name, importPath, category, description, deprecated,
    })),
  }));

  server.registerTool("get_component", {
    description: "Return a component's Kotlin import, parameter types, defaults, variants, usage, and constraints.",
    inputSchema: componentInput,
    annotations,
  }, ({ name }) => {
    const component = componentByName(name);
    return component ? response({ component }) : unknownComponent(name);
  });

  server.registerTool("get_usage_example", {
    description: "Return Kotlin imports and a Compose snippet using an approved MarketKit component.",
    inputSchema: componentInput,
    annotations,
  }, ({ name }) => {
    const component = componentByName(name);
    return component ? response({ name: component.name, ...component.example }) : unknownComponent(name);
  });

  server.registerTool("get_design_tokens", {
    description: "Return the semantic theme accessors, token roles, and shared dp values used by MarketKit.",
    inputSchema: emptyInput,
    annotations,
  }, () => response(designTokens));

  server.registerTool("get_accessibility_guidelines", {
    description: "Return accessibility guidance for building and checking MarketKit Compose UI.",
    inputSchema: emptyInput,
    annotations,
  }, () => response({ guidelines: accessibility }));

  server.registerTool("get_migration_guide", {
    description: "Return deprecation and migration guidance for the current MarketKit library release.",
    inputSchema: emptyInput,
    annotations,
  }, () => response(migration));
  return server;
});
