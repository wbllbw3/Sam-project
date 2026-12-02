# Class 06 — user guide and developer notes

Everything the game does, and how to check it. The app is one file:
`SAM_CLASS_06_GACHA.html`.

## 1. Running it

Double-click the file. If your browser refuses `localStorage` on `file://`, serve the
folder instead:

```bash
cd class-06
python -m http.server 8000
# http://localhost:8000/SAM_CLASS_06_GACHA.html
```

No install, no build, no network. The language switch (EN / 中文) is on the start screen
and in the header; the choice is saved.

## 2. The four pages

The bar at the bottom of the window switches pages and never scrolls away. Keyboard
`1` `2` `3` `4` do the same, `5` opens settings, `Esc` closes a sheet.

### Draw

Left column: pulls left, pity counter (`17 / 65`), the live SSR chance, totals. Right
side: the result of the last pull, then the rate table.

- **Pull ×1** costs 1, **Pull ×10** costs 10. Both disable when the balance is short.
- The result header summarises the batch: `1 SSR · 2 SR · 7 R · 3 new`.
- Cards animate in with a 45 ms stagger. An SSR frame keeps a slow gold sweep; everything
  stops if the system asks for reduced motion.
- A **NEW** badge marks a card you had never owned before this batch.
- On a phone the result sits directly under the balance: pulling scrolls it into view, the
  buttons stay docked above the tab bar.
- **Start game** morphs the poster's five cards into the Draw page over ~1.15 s: they
  gather, flip to their backs, then fly into the stage while the game fades up. With
  `prefers-reduced-motion` the swap is instant.

### Collection

All 16 cards. Owned cards show a name and `×n`; missing ones stay a grey silhouette with
`???`. The bar counts unique cards (`11 / 16`).

- Click or press Enter on a card for details: copies, first and last pull, dust value.
- **Dust** (top left) is paid by duplicates: R 2, SR 15, SSR 60.
- **Pick SR · 400** / **Pick SSR · 2 000** exchange dust for any card you are missing; the
  sheet lists only what is missing and is disabled while you cannot afford it.

### History

Totals — pulls, R, SR, SSR, actual SSR rate — then the last 200 draws, newest first, each
row colour-coded by rarity. The list scrolls inside its own box; the page stays short.

### Fortune

A reading of your own results, unlocked at **two SSR** (below that it shows `0 / 2` slots
and says what it needs).

- A verdict from 凶 · 末吉 · 平 · 小吉 · 中吉 · 大吉 with a 0–100 luck index.
- `Higher than N% of 400 simulated runs of the same length`: the page replays your pull
  count through the same rates and pity with a fixed seed, then compares your SSR, SR and
  collection numbers with that expectation.
- Four evidence lines: SSR found vs expected, pulls per SSR, longest dry streak, collection.
- Deterministic: the same save always reads the same, on every reload.

## 3. Numbers

| Item | Value |
| --- | --- |
| Pool | 16 cards — 6 R dots, 6 SR flat shapes, 4 SSR solids |
| Rates | R 80%, SR 18%, SSR 2% |
| Effective SSR | ~3.32% with pity; 30.1 pulls per SSR; median 229 pulls for all 16 cards |
| Pity | 2% for pulls 1–40, then +4 points each pull, 100% at 65 |
| Ten-pull | always one SR or SSR; the forced slot uses the current pity rate |
| Dust | 2 / 15 / 60 per duplicate; exchange 400 SR, 2 000 SSR |

The in-page rate table is computed from those constants, so it cannot drift from the draw.

## 4. Saving

`localStorage` key `sam_gacha_v1`, schema v3:

```json
{ "v": 3, "left": 920, "used": 80, "counter": 17,
  "stats": {"R": 62, "SR": 16, "SSR": 2},
  "owned": {"solid-cube": 1}, "cards": {"solid-cube": {"n": 1, "first": 0, "last": 0}},
  "seen": {"solid-cube": 1}, "dust": 46,
  "history": [{"id": "dot-circle", "rarity": "R", "n": 80, "t": 0}],
  "lastPull": {"cards": ["dot-circle"], "fresh": ["solid-cube"], "at": 0},
  "activeTab": "gacha", "lang": "en" }
```

- Older saves are migrated on load: `owned` and `cards` are rebuilt from each other, and
  first/last pull dates come from the history rows.
- Storage full or blocked: the page keeps playing and says so once.
- A corrupted value is copied to `sam_gacha_v1_backup` before the game starts fresh.
- Settings → **Export save** downloads the JSON; **Import save** reads it back.
- Settings → **Reset progress** keeps one backup and offers **Undo** in the same sheet.

## 5. Checking it

**In the page**: `SAM_CLASS_06_GACHA.html?selftest=1` runs ten checks and puts the result in
the document title (`SELFTEST PASS …`) and in a sheet. The same list is in settings →
**Run self-test**.

**From the command line**: `node selftest.js` parses the constants out of the HTML and
re-derives the same numbers independently.

**Manual pass** (about two minutes):

1. Start → the rules drawer opens and closes, both languages.
2. Pull ×10 twice → summary row, NEW badges, dust toast if a duplicate appeared.
3. Collection → open a card, check copies and dates; exchange a missing SR if you have 400.
4. History → totals match the Draw page.
5. Fortune → `Even`/`中吉` style verdict, evidence, verdict scale.
6. Settings → export, import, reset, undo.
7. Reload → balance, last pull and the current tab are back.
8. Narrow the window under 700 px → result first, buttons docked, nothing overlapping.

## 6. Known limits

- Dust exchange deliberately only covers the two rare tiers, so the last cards still take
  luck or patience (median 229 pulls for the full set).
- Cards are the same 16 shapes as class 05; this version is about the interaction, not new art.
- `toLocaleDateString` follows the browser, so a date may read `2 Dec` or `12月2日`.
