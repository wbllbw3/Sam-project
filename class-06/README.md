# Class 06 — Gacha Simulator, final build

The finished version of the class-05 gacha game, rebuilt against the review notes in
`Gacha_Simulator_改进建议 (1).docx`. Still one HTML file, plain JavaScript, no build step
and no network calls.

Open `SAM_CLASS_06_GACHA.html` and press **Start game**.

| Start screen | Draw | Collection |
| --- | --- | --- |
| ![Start screen](start.png) | ![Draw page](screenshot.png) | ![Collection page](collection.png) |

| Fortune | Card detail | Phone width |
| --- | --- | --- |
| ![Fortune page](fortune.png) | ![Card detail](modal.png) | ![Mobile layout](mobile.png) |

## Files

| File | What it is |
| --- | --- |
| [`SAM_CLASS_06_GACHA.html`](SAM_CLASS_06_GACHA.html) | The whole app: markup, CSS, JavaScript and SVG card art inlined. |
| [`SAM_CLASS_06_NOTES.md`](SAM_CLASS_06_NOTES.md) | User guide and developer notes: pages, controls, rates, dust, save format, tests. |
| [`CHANGELOG.md`](CHANGELOG.md) | What changed from class 05, item by item against the review notes. |
| [`selftest.js`](selftest.js) | Node check of the draw maths that parses the constants out of the HTML. |
| `start.png`, `screenshot.png`, `collection.png`, `fortune.png`, `modal.png`, `mobile.png` | Screenshots above. |

## Quick start

Double-click `SAM_CLASS_06_GACHA.html`, or serve the folder if the browser blocks
`file://` for local storage:

```bash
python -m http.server 8000
# http://localhost:8000/class-06/SAM_CLASS_06_GACHA.html
```

## What the review asked for, and what it got

| Review point | In this build |
| --- | --- |
| The result was below the fold on a phone; a ten-pull changed nothing on screen | Below 700 px the layout turns into a single column ordered balance → pity → **result** → buttons; the buttons become a dock pinned above the tab bar and a pull scrolls the result into view |
| The start screen was a wall of six rule cards | A hand of five cards, one sentence, three bullets, one button; the six rules moved into a **Full rules** drawer |
| No pull drama | Cards fly in with a 45 ms stagger and the SSR frame sweeps once; a synthetic summary row (`1 SSR · 2 SR · 7 R · 3 new`) lands first |
| Duplicates were invisible | Duplicates pay dust (R 2 / SR 15 / SSR 60), a dust bar shows the balance, and every card gets a **NEW** badge the first time |
| No way to target a missing card | Dust exchange: 400 dust picks any missing SR, 2 000 picks any missing SSR |
| Reloading lost the last pull and the current page | Save v3 stores the last pull and the active tab; both come back on reload |
| `window.confirm` for reset | Reset lives in a settings sheet, keeps one backup and offers **Undo** |
| Every pull re-rendered every page | Only the visible tab renders; collection and history refresh when opened |
| Rates could drift from the code | The rate table is derived from `BASE_SSR` / `AND_RATE` and states the pity-inflated `3.3%` next to the base `2%` |
| Thin grey text, no focus rings | Contrast tokens, a gold focus ring, tabular numerals, reduced-motion respected |

## Spec in one table

| Item | Decision |
| --- | --- |
| Card pool | 16 cards: 6 dots (R), 6 flat shapes (SR), 4 solids (SSR) |
| Rarity rates | R 80%, SR 18%, SSR 2% (equal split inside each rarity) |
| Effective SSR rate | ~3.3% once pity is averaged in; 30.1 pulls per SSR over 20 000 draws |
| Pity | 2% flat for pulls 1–40; +4 points per pull after that; guaranteed at 65 |
| Ten-pull | at least one SR or SSR, the forced slot rolls SSR at the current pity rate |
| Balance | 1 000 pulls, single costs 1, ten-pull costs 10 |
| Dust | R 2, SR 15, SSR 60 per duplicate; exchange 400 (SR) / 2 000 (SSR) |
| Pages | start screen → Draw / Collection / History / Fortune, bottom tab bar |
| Save | `localStorage` key `sam_gacha_v1`, schema v3, one-step undo backup |
| Extras | EN / 中文, keyboard `1`–`4` for tabs and `5` for settings, `Esc` closes sheets, 10 000-draw simulation, `?selftest=1` |

## Verification

- In-page self-test (`?selftest=1`, or settings → Run self-test): 10 checks over the pity
  curve, 20 000 live draws, the ten-pull guarantee and the dust scale. Last run: all pass.
- `node class-06/selftest.js` re-derives the same numbers from the constants in the HTML.
- Flow checked in headless Chrome at 1440 px and 390 px: start → pull → summary → collection
  → card detail → exchange → settings → reset → undo, in both languages.
- Save migrations: a v1 save (no `cards`), a v3 save, and a corrupt value (kept under
  `sam_gacha_v1_backup` instead of being silently dropped).

## Browser support

Any current Chrome, Edge, Firefox or Safari. It uses `localStorage`, SVG, CSS grid and
`Element.closest` — nothing newer. No cookies, no consent banner, no tracking.
