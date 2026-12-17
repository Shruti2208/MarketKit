# MarketKit MCP server

A local, read-only design system reference for coding agents. It uses the [official TypeScript MCP SDK](https://github.com/modelcontextprotocol/typescript-sdk) over standard input and output. It serves bundled metadata and does not use customer data, credentials, or a remote service.

## Set up a coding agent

Use Node.js 22 or newer with npm. From the repository root, run:

```sh
cd tooling/mcp-server
npm ci
npm run build
```

Register a local **stdio** server named `marketkit` in your MCP client. Set its command to `node` and its sole argument to the absolute path to `tooling/mcp-server/dist/server.js`. If your editor cannot find Node, use the absolute path printed by `command -v node`.

For example, add the entry below to the `mcpServers` object in a workspace-root `.mcp.json` for [VS Code with Copilot](https://code.visualstudio.com/docs/agents/reference/mcp-configuration):

```json
{
  "mcpServers": {
    "marketkit": {
      "type": "stdio",
      "command": "node",
      "args": ["/absolute/path/to/marketkit-android/tooling/mcp-server/dist/server.js"]
    }
  }
}
```

Reload or restart the connection after rebuilding. Ask the agent to call `list_components`, then request details for the components it chooses.

## Tools

| Tool | Input | Result |
| --- | --- | --- |
| `list_components` | Optional `query` | A list of matching names, import paths and descriptions. Search is case-insensitive and matches every term. Try `basket count`. |
| `get_component` | `name` | Kotlin parameters, required fields, defaults, allowed variants, usage, accessibility, constraints and deprecation status. |
| `get_usage_example` | `name` | Imports and a short Compose snippet. The caller supplies any state and callbacks referenced in the example. |
| `get_design_tokens` | Empty object | Theme accessors, semantic roles and shared dp values. Kotlin resolves brand and appearance values at runtime. |
| `get_accessibility_guidelines` | Empty object | Guidance for touch targets, text scaling, TalkBack and feedback. |
| `get_migration_guide` | Empty object | Guidance for the current release. The 0.1.0 baseline has no component migrations. |

Successful tool results include `metadataVersion` (the response format) and `libraryVersion` (the MarketKit Android API version). They expose both structured JSON and a text fallback. Unknown names produce a tool error.

## Delivery summary demo

The coding agent used the local server to look up a container and action for a delivery summary. Searching for `delivery summary` returned `MkCard`, and searching for `checkout` returned `MkButton`. The card metadata showed the `Subtle` tone and its column content slot. The button snippet and theme guidance supplied the CTA API and spacing roles used in the preview.

The resulting [delivery summary screen](../../apps/studio/src/debug/kotlin/dev/marketkit/studio/preview/McpDeliverySummaryPreviews.kt) is a debug-only Compose preview. In Android Studio it uses the existing Bloom, Mono and Volt preview matrix for light and dark mode. In interactive preview, **Continue** confirms the demo selection.

Replay the MCP calls and check the build from the repository root:

```sh
npm --prefix tooling/mcp-server run demo
./gradlew :apps:studio:assembleDebug
```

The demo command launches the built server over stdio and prints the results. Gradle compiles the preview as part of the Studio debug APK.

## Maintaining metadata

When a public shared component changes, update `src/components.ts` in the same change. Keep semantic token guidance in `src/guidance.ts` aligned with the theme and token sources. Run `npm --prefix tooling/mcp-server test` from the repository root. It builds TypeScript, checks the documented API and token properties against Kotlin, and starts a subprocess to exercise the MCP tool calls over stdio.
