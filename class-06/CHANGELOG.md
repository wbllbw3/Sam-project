# Changelog — class 06

The class-05 build is kept untouched in `../class-05/`. This folder is the final version,
reworked against `Gacha_Simulator_改进建议 (1).docx`.

## Save format

- **v1 → v3.** `{left, used, counter, stats, owned, history, lang}` became
  `{…, cards, seen, dust, lastPull, activeTab}`.
- `cards` keeps `{n, first, last}` per card id; `owned` is kept as a 0/1 index for
  compatibility and rebuilt from `cards` on load.
- Older saves migrate on load: first/last pull dates come from the history rows.
- A corrupted value is copied to `sam_gacha_v1_backup` instead of being silently replaced.
- A failed write (quota, private mode) surfaces once as a toast instead of throwing.

## Layout

- **Mobile is the first target now.** Below 700 px the two-column layout becomes one column
  ordered balance → pity → result → buttons → totals → rates → help. The buttons turn into
  a dock pinned above the tab bar. A pull scrolls the result into view.
- The tab bar stays a direct child of `<body>`; sheets and toasts live there too, so no
  transformed ancestor can break their positioning.
- Cards use a fixed rhythm per breakpoint: three columns on a phone, five on a laptop.

## Start screen

- A hand of five cards (SR star, R triangle, SSR cube, SR pentagon, R cross) replaces the
  six-card wall.
- One lede, three bullets, one button (**Start game** / **Continue · 920**).
- The six rules moved into a **Full rules** drawer; the `?` button in the header reopens it.

## Start → draw hand-off

- The start screen no longer cuts to the game. Pressing **Start game** cross-fades:
  the poster drifts up and blurs out while its five cards lift away (60 ms stagger),
  the game fades in on top from 20 px below with a short focus pull, its panels stagger
  in by 60 ms, and the tab bar slides up last.
- A soft gold veil flashes once at the hand-over so the two screens never both look flat.
- Total run 660 ms; the swap happens after the fade, so there is no empty frame and no
  scroll jump. `prefers-reduced-motion` skips all of it and swaps instantly.

## Pulling

- Cards animate with a 45 ms stagger; the SSR frame sweeps gold once instead of spinning
  forever; reduced motion disables all of it.
- A summary row (`1 SSR · 2 SR · 7 R · 3 new`) appears above the cards.
- NEW badges for first copies, persisted through `seen`.
- The last pull is saved and restored after a reload.

## Collection

- Duplicates pay **dust**: R 2, SR 15, SSR 60, with a running total in the header.
- **Pick SR · 400** / **Pick SSR · 2 000**: spend dust on any missing card of that tier.
- Card detail sheet: copies, first pull, last pull, dust value.
- Counts come from `cards.n`, not from the 0/1 `owned` index.

## History, rates, fortune

- History and the summary are lazy: they render when the tab opens, not on every pull.
- The rate table is derived from `BASE_SSR` and `AND_RATE`; the SSR row also states
  `≈ 1/200` and the panel header shows `Base 2% · ~3.3% with pity`.
- Fortune is unchanged in behaviour, but its inputs now come from the v3 save (cards) and
  it renders only when opened.

## Settings and resilience

- New header gear opens a settings sheet: export save, import save, reset progress, run
  self-test.
- Reset no longer uses `window.confirm`: it is a two-step sheet with **Undo** backed by a
  single backup slot.
- `?selftest=1` runs ten checks over the pity curve, 20 000 draws, the ten-pull guarantee
  and the dust scale; `node selftest.js` repeats them from the command line.

## Accessibility and polish

- Contrast tokens (`--muted: #8fa0b5`), 12 px type floor, tabular numerals.
- A visible gold `:focus-visible` ring on every control; cards are focusable and open with
  Enter.
- Sheets close on `Esc` or a click on the backdrop; the body scroll is locked while open.
- `prefers-reduced-motion` turns off the stagger, the sweep and the page transitions.

## Not done

- No new card art: the 16 shapes are the class-05 set.
- No audio, no pity-timer animation, no shareable result image — all listed in the review
  as "nice to have, only if time allows".
