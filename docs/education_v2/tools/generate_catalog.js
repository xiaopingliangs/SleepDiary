#!/usr/bin/env node
/**
 * One-off content tool (not an app dependency).
 * Reads the Education v2 scenario Markdown files and emits the draft catalogs
 * used by the Android content pipeline.
 */
const fs = require("fs");
const path = require("path");

const repoRoot = path.resolve(__dirname, "..", "..", "..");
const docsDir = path.join(repoRoot, "docs", "education_v2");
const samplesDir = path.join(docsDir, "samples");
const outDir = path.join(repoRoot, "app", "src", "main", "resources", "education_v2");

function readFrontMatter(file) {
  const text = fs.readFileSync(file, "utf8");
  const match = text.match(/```text\s*\r?\n([\s\S]*?)```/);
  if (!match) throw new Error(`Missing front matter: ${file}`);
  const fields = {};
  for (const rawLine of match[1].split(/\r?\n/)) {
    const line = rawLine.trim();
    if (!line) continue;
    const idx = line.indexOf(":");
    if (idx <= 0) continue;
    const key = line.slice(0, idx).trim();
    const value = line.slice(idx + 1).trim();
    fields[key] = value;
  }
  return fields;
}

function splitList(value) {
  return String(value || "")
    .split(",")
    .map((item) => item.trim())
    .filter(Boolean);
}

const sampleFiles = fs
  .readdirSync(samplesDir)
  .filter((name) => /^S[0-6]-\d{2}\.md$/.test(name))
  .sort();

const scenarios = sampleFiles.map((name) => {
  const fields = readFrontMatter(path.join(samplesDir, name));
  const required = [
    "scenarioId",
    "moduleId",
    "title",
    "objective",
    "estimatedMinutes",
    "learningType",
    "interactionPattern",
    "cbtiDomain",
    "conceptRefs",
    "cbtiRecommendedOptionId",
    "boundaryNotice",
    "reviewStatus",
  ];
  for (const key of required) {
    if (!fields[key]) throw new Error(`${name}: missing ${key}`);
  }
  return {
    scenarioId: fields.scenarioId,
    moduleId: fields.moduleId,
    title: fields.title,
    objective: fields.objective,
    estimatedMinutes: Number(fields.estimatedMinutes),
    learningType: fields.learningType,
    interactionPattern: fields.interactionPattern,
    cbtiDomains: splitList(fields.cbtiDomain),
    conceptRefs: splitList(fields.conceptRefs),
    cbtiRecommendedOptionId: fields.cbtiRecommendedOptionId,
    boundaryNotice: fields.boundaryNotice,
    reviewStatus: fields.reviewStatus,
  };
});

const conceptGraph = fs.readFileSync(path.join(docsDir, "CONCEPT_GRAPH.md"), "utf8");
const conceptRows = [];
for (const line of conceptGraph.split(/\r?\n/)) {
  if (!/^\| `C\d{2}` \|/.test(line)) continue;
  const cells = line.split("|").map((cell) => cell.trim());
  const conceptId = cells[1].replace(/`/g, "");
  conceptRows.push({
    conceptId,
    term: cells[2],
    plain: cells[3],
    scenarioIds: [],
  });
}

const conceptById = new Map(conceptRows.map((concept) => [concept.conceptId, concept]));
for (const scenario of scenarios) {
  for (const conceptId of scenario.conceptRefs) {
    const concept = conceptById.get(conceptId);
    if (!concept) throw new Error(`${scenario.scenarioId}: unknown concept ${conceptId}`);
    if (!concept.scenarioIds.includes(scenario.scenarioId)) {
      concept.scenarioIds.push(scenario.scenarioId);
    }
  }
}

const conceptCatalog = {
  schemaVersion: "CONCEPT_CATALOG_SCHEMA_1.0",
  catalogVersion: "CONCEPT_CATALOG_2.0-DRAFT",
  locale: "zh-CN",
  concepts: conceptRows.map((concept) => ({
    ...concept,
    scenarioIds: concept.scenarioIds.sort(),
  })),
};

const scenarioCatalog = {
  schemaVersion: "SCENARIO_CATALOG_SCHEMA_1.0",
  catalogVersion: "SCENARIO_CATALOG_2.0-DRAFT",
  locale: "zh-CN",
  scenarioCount: scenarios.length,
  conceptCount: conceptRows.length,
  scenarios: scenarios.sort((a, b) => a.scenarioId.localeCompare(b.scenarioId)),
};

fs.mkdirSync(outDir, { recursive: true });
fs.writeFileSync(
  path.join(outDir, "scenario_catalog_2_0.json"),
  JSON.stringify(scenarioCatalog, null, 2) + "\n",
  "utf8"
);
fs.writeFileSync(
  path.join(outDir, "concept_catalog_2_0.json"),
  JSON.stringify(conceptCatalog, null, 2) + "\n",
  "utf8"
);

console.log(`scenarios: ${scenarios.length}`);
console.log(`concepts: ${conceptRows.length}`);
console.log(`wrote: ${outDir}`);
