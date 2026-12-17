import { fileURLToPath } from "node:url";
import { Client } from "@modelcontextprotocol/client";
import { StdioClientTransport } from "@modelcontextprotocol/client/stdio";

export async function withClient(run) {
  const client = new Client({ name: "marketkit-local-check", version: "1.0.0" });
  const transport = new StdioClientTransport({
    command: process.execPath,
    args: [fileURLToPath(new URL("../dist/server.js", import.meta.url))],
  });

  try {
    await client.connect(transport);
    return await run(client);
  } finally {
    await transport.close();
  }
}
