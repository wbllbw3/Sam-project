# Class 09 — Improving the UI: usability, ergonomics, quality

The question on the board:

> **1) How can you improve your UI?** — usability, ergonomics, quality.

I answer it in three parts, then show what the final build (`class-06`) already does and what
I would still improve.

## 1. Usability — can people do the task easily?

Usability is about whether a person can reach their goal without confusion or error.

- **One clear primary action per screen.** On Draw, the two pull buttons are the biggest
  controls; everything else is secondary. On the start screen the only primary button is
  "Start game".
- **Show the state at all times.** A player should see pulls left, the pity count, the current
  SSR chance and which page they are on without looking for it.
- **Immediate feedback.** After a pull the result cards and a summary line appear at once; a
  toast confirms dust or an exchange; a disabled button says why it is disabled.
- **Recognition over recall.** Show the rates and the rules next to the draw (the drop-rate
  panel and the "How to use" section), instead of expecting the player to remember them.
- **Prevent and recover from errors.** Reset asks for confirmation and can be undone; an
  imported save is validated; a corrupt save is backed up before starting fresh.
- **Consistency.** Every page uses the same header, tab bar, language switch, card style and
  wording. EN and 中文 have the same keys, so switching language never loses information.
- **Accessibility.** Keyboard operation (1–4 to switch pages), visible focus rings, `aria-label`
  on icon buttons, `prefers-reduced-motion` support, and labels in addition to colour.
- **Mobile layout.** On a phone the result sits above the controls and the pull buttons are in
  a fixed bottom bar, so the outcome is visible immediately after tapping Pull.
- **Progressive disclosure.** The start screen shows three short rules and hides the full
  rule list behind "Full rules"; advanced actions (settings, self-test, export) live behind
  one gear button instead of crowding the game.

## 2. Ergonomics — is it comfortable to use?

Ergonomics is about the physical and cognitive effort of the interface.

- **Thumb zone.** On small screens the primary actions (Pull ×1 / ×10) and the tab bar sit at
  the bottom of the screen where a thumb can reach them.
- **Target size and spacing.** Buttons are large (about 44–54 px high), with space between the
  single and ten-pull buttons so they are not tapped by mistake.
- **Visual hierarchy and reading.** Clear type scale, muted secondary text, strong contrast
  between background and content; one accent colour (gold) marks the important action and
  SSR rarity instead of decorating everything.
- **Working memory.** Related numbers are grouped: pulls left and pity in the left column,
  result summary next to the result cards; collection and history are separate pages.
- **Motion is meaningful and short.** The card entrance animation explains where the result
  comes from; it lasts about one second, can be skipped by the normal flow, and is removed
  under `prefers-reduced-motion`.
- **Dark theme.** Lower glare in a bright room and less eye strain in a dim one.
- **No dependency on a mouse.** Every page works with keyboard and touch.

## 3. Quality — is it correct, consistent and maintainable?

- **A design system.** Colour tokens, an 8-point spacing scale, shared panel and card styles,
  one border radius and one shadow family, so new views look like the rest.
- **Correct rules made visible.** Drop rates sum to 100 %, the effective SSR rate including
  pity is shown as ≈3.3 %, and the 65-pull guarantee is stated. The self-test recomputes the
  draw maths independently.
- **Robust state.** The save has a schema version, migration from v2, a backup copy, undo
  after reset, export/import and a clear message if storage is unavailable.
- **Performance.** One HTML file, no network calls, hand-written SVG shapes instead of image
  files; the page loads instantly and the animations use transforms/opacity.
- **Tests and evidence.** `?selftest=1` runs DOM assertions, `node selftest.js` checks the
  probability model, and the README includes fresh screenshots for every page.
- **Documentation.** README, notes, changelog and this answer describe every decision, so a
  reviewer can see what changed and why.
- **Bilingual parity.** English and Chinese are checked side by side; no page shows a raw key.

## What the final build already does

| Lens | In `class-06/SAM_CLASS_06_GACHA.html` |
| --- | --- |
| Usability | Start rules, result summary, NEW badges, locked silhouettes, card detail sheet, exchange flow with "need more dust" message, keyboard tabs, help dialog, settings with export/import/reset/self-test, toast and undo, EN/中文, mobile result-above-controls |
| Ergonomics | Large tap targets, bottom tab bar and pull bar, clear hierarchy, gold accent for primary action and SSR, dynamic `100dvh` layout, reduced-motion support, dark theme, `aria-label`s |
| Quality | Single file, no dependencies, deterministic fortune simulation, save schema v3 with migration, backup and undo, self-tests, screenshots, README/notes/changelog |

## What I would improve next

1. **User test with real people.** Ask 5 classmates to do three tasks (draw once, find a
   missing card, interpret the fortune page) and time them. That is the only real evidence
   for usability.
2. **Collection filters and history filters.** With 200 history rows a rarity filter or search
   would save scrolling.
3. **A short first-run tour.** Three tooltips on Draw would explain pity and dust for new
   players; the start screen already shows the rules, but not where the numbers are.
4. **Screen-reader announcements for results.** `aria-live` on the result summary so the drawn
   cards are announced, not only drawn.
5. **Colour-blind check.** Rarity is already text as well as colour, but the SSR gold and SR
   blue should be checked for contrast in a simulator.
6. **Optional sound and vibration settings.** Small but physical feedback; must be off by
   default and respect the OS reduced-motion/quiet settings.
7. **A light theme option.** The dark theme is comfortable but a high-contrast light theme
   would help use in very bright rooms.
