import assert from "node:assert/strict";
import { readdirSync, readFileSync } from "node:fs";
import test from "node:test";
import { components, variants } from "../dist/components.js";
import { designTokens, libraryVersion } from "../dist/guidance.js";

const root = new URL("../../../", import.meta.url);
const read = (path) => readFileSync(new URL(path, root), "utf8");
const componentDir = "design-system/components/src/main/kotlin/dev/marketkit/components/";
const sources = readdirSync(new URL(componentDir, root))
  .filter((name) => name.endsWith(".kt"))
  .map((name) => read(componentDir + name));

test("metadata tracks the shared Kotlin composables and their signatures", () => {
  const declarations = sources.flatMap((source) => {
    const packageName = source.match(/^package (\S+)/m)[1];
    return [...source.matchAll(/^((?:@[^\n]+\n)*)fun (Mk\w+)\(([\s\S]*?)\) \{/gm)]
      .map(([, annotations, name, signature]) => ({
        name, packageName, signature, deprecated: /^@Deprecated\b/m.test(annotations),
      }));
  });

  assert.deepEqual(components.map(({ name }) => name).sort(), declarations.map(({ name }) => name).sort());
  for (const component of components) {
    const declaration = declarations.find(({ name }) => name === component.name);
    assert.equal(component.importPath, `${declaration.packageName}.${component.name}`);
    assert.equal(component.deprecated, declaration.deprecated, component.name);
    // Signatures in this library use named parameters and single-line defaults.
    const parameters = declaration.signature.trim().replace(/,$/, "").split(/,\s*(?=\w+:)/)
      .map((parameter) => {
        const [, name, type, defaultValue] = parameter.trim().match(/^(\w+): (.*?)(?: = (.*))?$/);
        return { name, type, required: defaultValue === undefined, defaultValue };
      });
    assert.deepEqual(component.parameters.map(({ name, type, required, defaultValue }) =>
      ({ name, type, required, defaultValue })), parameters, component.name);
    assert.ok(component.example.imports.includes(component.importPath), component.name);
  }
});

test("allowed variants track the Kotlin enum entries", () => {
  for (const [name, values] of Object.entries(variants)) {
    const source = sources.find((text) => text.includes(`enum class ${name}`));
    const body = source.match(new RegExp(`enum class ${name}\\b[^\\{]*\\{([^}]*)\\}`))[1];
    const entries = name === "MkGlyph"
      ? [...body.matchAll(/^\s*(\w+)\("/gm)].map(([, entry]) => entry)
      : body.split(",").map((entry) => entry.trim()).filter(Boolean);
    assert.deepEqual(values, entries, name);
  }
});

test("library version and documented token accessors track Gradle and Kotlin", () => {
  assert.equal(libraryVersion, read("gradle/libs.versions.toml").match(/^marketkit = "([^"]+)"/m)[1]);
  const [primitives, theme] = designTokens.sources.map(read);
  const constants = new Map([...primitives.matchAll(/const val (\w+) = (\d+)$/gm)]
    .map(([, name, value]) => [name, Number(value)]));

  function readDpObject(name) {
    const body = theme.match(new RegExp(`object ${name} \\{([\\s\\S]*?)\\n\\}`))[1];
    return Object.fromEntries([...body.matchAll(/val (\w+) = (?:PrimitiveTokens\.)?(\w+)\.dp/g)]
      .map(([, key, value]) => [key, constants.get(value) ?? Number(value)]));
  }

  assert.deepEqual(designTokens.brands, primitives.match(/enum class MarketKitBrand \{ (.+) \}/)[1].split(", "));
  assert.deepEqual(Object.keys(designTokens.colors),
    [...theme.matchAll(/val (\w+) = colors\.\w+\.color\(\)/g)].map(([, name]) => name));
  assert.deepEqual(designTokens.shapeRoles,
    [...theme.matchAll(/val (\w+) = RoundedCornerShape/g)].map(([, name]) => name));
  assert.deepEqual(designTokens.typographyRoles,
    [...theme.matchAll(/(\w+) = TextStyle\(/g)].map(([, name]) => name));
  assert.deepEqual(designTokens.spacingDp, readDpObject("MkSpacing"));
  assert.deepEqual(designTokens.sizingDp, readDpObject("MkSizing"));
  assert.deepEqual(designTokens.elevationDp, readDpObject("MkElevation"));
});
