/**
 * Class 06 — independent check of the draw maths.
 *
 * This does not import the page: it reads the constants out of
 * SAM_CLASS_06_GACHA.html and re-implements the pity curve, the draw and the
 * ten-pull guarantee in plain Node. If the page and this file disagree, one of
 * them has drifted.
 *
 *   node selftest.js          # prints each check, exits 1 on failure
 */

const fs = require("fs");
const path = require("path");

const html = fs.readFileSync(path.join(__dirname, "SAM_CLASS_06_GACHA.html"), "utf8");

function num(name) {
  const m = html.match(new RegExp(`var\\s+${name}\\s*=\\s*([0-9.]+)`));
  if (!m) throw new Error(`constant ${name} not found in the HTML`);
  return Number(m[1]);
}

const BASE_SSR = num("BASE_SSR");
const AND_RATE = num("AND_RATE");
const PITY_START = num("PITY_START");
const PITY_STEP = num("PITY_STEP");
const HARD_PITY = num("HARD_PITY");

const dustMatch = html.match(/var\s+DUST\s*=\s*\{([^}]*)\}/);
if (!dustMatch) throw new Error("DUST not found");
const DUST = {};
dustMatch[1].split(",").forEach((pair) => {
  const [k, v] = pair.split(":").map((s) => s.trim().replace(/"/g, ""));
  if (k) DUST[k] = Number(v);
});

const exMatch = html.match(/var\s+EXCHANGE\s*=\s*\{([^}]*)\}/);
if (!exMatch) throw new Error("EXCHANGE not found");
const EXCHANGE = {};
exMatch[1].split(",").forEach((pair) => {
  const [k, v] = pair.split(":").map((s) => s.trim().replace(/"/g, ""));
  if (k) EXCHANGE[k] = Number(v);
});

/* ------------------------------------------------------------- the maths */

function ssrRate(counter) {
  const n = counter + 1;
  if (n <= PITY_START) return BASE_SSR;
  return Math.min(1, BASE_SSR + PITY_STEP * (n - PITY_START));
}

function mulberry32(seed) {
  let a = seed >>> 0;
  return function () {
    a = (a + 0x6d2b79f5) >>> 0;
    let t = a;
    t = Math.imul(t ^ (t >>> 15), t | 1);
    t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

function roll(rng, counter) {
  const pSsr = ssrRate(counter);
  if (rng() < pSsr) return { rarity: "SSR", counter: 0 };
  const rest = 1 - pSsr;
  if (rng() < AND_RATE / rest) return { rarity: "SR", counter: counter + 1 };
  return { rarity: "R", counter: counter + 1 };
}

function drawTen(rng, counter) {
  const out = [];
  for (let i = 0; i < 10; i++) {
    const r = roll(rng, counter);
    out.push(r.rarity);
    counter = r.counter;
  }
  if (!out.some((r) => r !== "R")) {
    // The forced slot: SSR at the current pity rate, otherwise SR.
    const slot = 9;
    out[slot] = rng() < ssrRate(counter) ? "SSR" : "SR";
  }
  return out;
}

/* ---------------------------------------------------------------- checks */

const checks = [];
function check(name, ok, detail) {
  checks.push({ name, ok, detail });
}

check("pity(0) is 2%", Math.abs(ssrRate(0) - 0.02) < 1e-9, ssrRate(0).toFixed(4));
check(`pull ${PITY_START} is still 2%`, Math.abs(ssrRate(PITY_START - 1) - 0.02) < 1e-9, ssrRate(PITY_START - 1).toFixed(4));
check(`pull ${PITY_START + 1} is 6%`, Math.abs(ssrRate(PITY_START) - 0.06) < 1e-9, ssrRate(PITY_START).toFixed(4));
check(`pull ${HARD_PITY} is 100%`, Math.abs(ssrRate(HARD_PITY - 1) - 1) < 1e-9, ssrRate(HARD_PITY - 1).toFixed(4));

const draws = 20000;
const rng = mulberry32(20261118);
let counter = 0;
const tally = { R: 0, SR: 0, SSR: 0 };
const gaps = [];
let gap = 0;
for (let i = 0; i < draws; i++) {
  const r = roll(rng, counter);
  counter = r.counter;
  tally[r.rarity]++;
  if (r.rarity === "SSR") {
    gaps.push(gap + 1);
    gap = 0;
    counter = 0;
  } else {
    gap++;
  }
}
const ssrRateSeen = tally.SSR / draws;
const avgGap = gaps.reduce((a, b) => a + b, 0) / gaps.length;
const maxGap = Math.max(...gaps);

check("20k draws: SSR 2.5–4.2%", ssrRateSeen > 0.025 && ssrRateSeen < 0.042, (ssrRateSeen * 100).toFixed(2) + "%");
check("20k draws: R 78–82%", tally.R / draws > 0.78 && tally.R / draws < 0.82, ((tally.R / draws) * 100).toFixed(1) + "%");
check("20k draws: no gap above hard pity", maxGap <= HARD_PITY, String(maxGap));
check("20k draws: average gap 25–36", avgGap > 25 && avgGap < 36, avgGap.toFixed(1));

const rng2 = mulberry32(964);
let misses = 0;
for (let i = 0; i < 2000; i++) {
  const batch = drawTen(rng2, 0);
  if (!batch.some((r) => r !== "R")) misses++;
}
check("2,000 ten-pulls: every batch has SR+", misses === 0, misses + " misses");

check("dust: SSR > SR > R", DUST.SSR > DUST.SR && DUST.SR > DUST.R, JSON.stringify(DUST));
check("exchange: SSR costs more than SR", EXCHANGE.SSR > EXCHANGE.SR, JSON.stringify(EXCHANGE));
check("exchange reachable within a full run", EXCHANGE.SSR < 1000 * DUST.SSR, `${EXCHANGE.SSR} < ${1000 * DUST.SSR}`);

/* ---------------------------------------------------------------- report */

let failed = 0;
console.log("class-06 gacha — draw self-test\n");
for (const c of checks) {
  if (!c.ok) failed++;
  console.log(`${c.ok ? "PASS" : "FAIL"}  ${c.name}` + (c.detail ? `   [${c.detail}]` : ""));
}
console.log(`\n${checks.length - failed}/${checks.length} passed`);
if (failed) process.exit(1);
