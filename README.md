# NE2303 — Final project

**Sam** · ID **202384014099** · Senior Capstone coursework repository.

The final deliverable is a browser game: a **gacha simulator** — sixteen cards, three
rarities, honest drop rates, a pity counter you can watch, a collection with dust, a draw
history and a fortune reading of your own luck. It is one HTML file with no dependencies,
no build step and no network calls.

**Play it:** double-click [`class-06/SAM_CLASS_06_GACHA.html`](class-06/SAM_CLASS_06_GACHA.html)
(or open [`index.html`](index.html), which does the same thing).

| Start | Draw |
| --- | --- |
| ![Start screen](class-06/start.png) | ![Draw page](class-06/screenshot.png) |

| Collection | Fortune |
| --- | --- |
| ![Collection](class-06/collection.png) | ![Fortune](class-06/fortune.png) |

## Where everything is

| Path | What it is |
| --- | --- |
| [`class-06/`](class-06/) | **The final build.** App, guide, changelog, self-test, screenshots. |
| [`class-06/README.md`](class-06/README.md) | What the final build does, what changed, how it was checked. |
| [`class-06/SAM_CLASS_06_NOTES.md`](class-06/SAM_CLASS_06_NOTES.md) | User guide and developer notes: pages, rates, dust, save format, tests. |
| [`class-06/CHANGELOG.md`](class-06/CHANGELOG.md) | Item-by-item response to the review notes for class 05. |
| [`class-07/`](class-07/) | OOP / types / class / object — written answers, same demo in Java and TypeScript. |
| [`class-08/`](class-08/) | Design patterns: definition, three categories, Singleton — written answers and Java / TypeScript demo. |
| [`class-09/`](class-09/) | Observer pattern POC (study notes + Java demo on gacha pull events), UI improvement answers (usability, ergonomics, quality) and data-format homework with my question. |
| [`class-06/selftest.js`](class-06/selftest.js) | `node selftest.js` — independent check of the draw maths. |
| [`class-05/`](class-05/) | The previous build, kept for comparison: same game before the review. |
| [`class-04/`](class-04/) | Python basics practice. |
| [`class-03/`](class-03/) | Week 3 progress check-in (written answers). |
| [`docs/project-overview.md`](docs/project-overview.md) | Stack, architecture diagrams and local setup notes. |
| [`SAM_PROJECT.md`](SAM_PROJECT.md) | Deliverables tracker, one row per class, and the submission rules. |

`class-10/` is a placeholder for the remaining session.

## What the final build includes

- **Draw** — 1 000 pulls, single or ten, 2 % SSR base with pity from pull 41 (+4 points each,
  guaranteed at 65), a ten-pull that always contains an SR or SSR, and a result summary
  (`1 SSR · 2 SR · 7 R · 3 new`) that appears the moment you pull.
- **Collection** — all 16 cards, duplicates paying dust (2 / 15 / 60), dust exchange for a
  missing SR (400) or SSR (2 000), NEW badges and a card-detail sheet.
- **History** — totals, the real SSR rate, and the last 200 draws.
- **Fortune** — a reading of your own results against 400 simulated runs of the same length:
  a verdict from 凶 to 大吉, a 0–100 luck index, and four evidence lines. Unlocks at two SSR.
- **Everywhere** — EN / 中文 on every screen, a save that survives a reload (schema v3 with
  migration, backup and undo), keyboard control, a phone layout where the result sits above
  the buttons, and `prefers-reduced-motion` respected.

## Running the game

Double-click `class-06/SAM_CLASS_06_GACHA.html`. If the browser blocks local storage on
`file://`, serve the folder:

```bash
cd class-06
python -m http.server 8000
# http://localhost:8000/SAM_CLASS_06_GACHA.html
```

Checks: open the game with `?selftest=1`, or run `node class-06/selftest.js`.

## Checking

The in-page self-test covers the pity curve, 20 000 live draws, the ten-pull guarantee and
the dust scale; `selftest.js` re-derives the same numbers from the constants in the HTML.
Both pass on the committed build. The layout was checked in headless Chrome at 1440 px and
390 px, and every save path (fresh, v1, v3, corrupt) was replayed.

## AI usage

I use **DeepSeek** as a coding and writing assistant — drafting documentation, diagrams and
code scaffolding. Everything it produces is read, edited and verified before it is committed;
the design decisions and the final submission are mine.

## License

MIT — see [LICENSE](LICENSE).
