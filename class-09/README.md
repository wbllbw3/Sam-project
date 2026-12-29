# Class 09 — Observer pattern POC

This session also has:

- UI improvement answers (usability, ergonomics, quality) in
  [`SAM_CLASS_09_UI.md`](SAM_CLASS_09_UI.md).
- The data-format homework and my question in
  [`SAM_CLASS_09_DATA_FORMAT.md`](SAM_CLASS_09_DATA_FORMAT.md).

The assignment:

1. Find the repo: <https://github.com/iluwatar/java-design-patterns>
2. Choose a pattern, study it, and implement it with my own example as a P.O.C.
3. Push the implementation to my GitHub project.

**Chosen pattern:** Observer (Behavioral). The course repo's chapter is at
<https://github.com/iluwatar/java-design-patterns/tree/master/observer>.

## What I studied in the reference

The iluwatar Observer example is a weather station. `Weather` is the *subject*: it keeps a
`List<WeatherObserver>` and has `addObserver`, `removeObserver` and `timePasses`, which
changes the current weather and calls `notifyObservers()`. When the weather changes, every
registered observer's `update(WeatherType)` runs. In the example the observers are `Orcs` and
`Hobbits`, and each prints a different message about the new weather. The subject does not
import `Orcs` or `Hobbits` — it only knows the `WeatherObserver` interface. That is the
whole point: the publisher has a one-to-many relationship with its subscribers and never
depends on the concrete classes.

## My own example: gacha pull events

The final game in `class-06` is about pulls, and one pull has several side effects at once:
the pity counter moves or resets, duplicates pay dust, the history is written, and the
fortune page unlocks at a second SSR. In the single HTML file those effects are functions
called from one place. In this Java POC the same idea is expressed with Observer:

```text
GachaMachine (subject) ──publishes──> PullEvent ──> GachaObserver
                                                     ├── PityTracker
                                                     ├── DustLedger
                                                     ├── HistoryLog
                                                     └── UnlockTracker
```

| Role | Class in my POC |
| --- | --- |
| Subject (publisher) | `GachaMachine` — `subscribe`, `unsubscribe`, `draw` |
| Observer interface | `GachaObserver` — `onPull(PullEvent)` |
| Concrete observers | `PityTracker`, `DustLedger`, `HistoryLog`, `UnlockTracker` |
| Event / data | `PullEvent(pullNumber, card)`, `Card(name, rarity)` |

`GachaMachine.draw()` picks the next card from a fixed script, builds a `PullEvent`, prints
the pull, and calls `onPull` on a copy of its observer list. The machine has no reference to
`PityTracker` or `DustLedger` — it only sees the `GachaObserver` interface. Subscribing and
unsubscribing at runtime lets the demo show one observer leaving (`HistoryLog` is removed
before pull 4 and stops recording) while the others keep working.

My example differs from the weather one on purpose: the weather is a *state* that each
observer reads, while here the event carries the pulled card. Either way the principle is
the same — the subject notifies dependents and does not know who they are.

## How to run

```bash
cd class-09
javac -encoding UTF-8 SAM_CLASS_09_OBSERVER.java && java SAM_CLASS_09_OBSERVER
```

Java 21 was used. The output is deterministic because the card sequence is fixed:

```text
pull 1: R Circle Dot
  PityTracker: 1 pull(s) since last SSR
  DustLedger: new card Circle Dot recorded
  HistoryLog: recorded pull #1
pull 2: SR Star
  PityTracker: 2 pull(s) since last SSR
  DustLedger: new card Star recorded
  HistoryLog: recorded pull #2
pull 3: SSR Cube
  PityTracker: SSR -> pity resets (was 2)
  DustLedger: new card Cube recorded
  HistoryLog: recorded pull #3
HistoryLog unsubscribed before pull 4
pull 4: R Circle Dot
  PityTracker: 1 pull(s) since last SSR
  DustLedger: duplicate Circle Dot -> +2 dust (total 2)
pull 5: SSR Sphere
  PityTracker: SSR -> pity resets (was 1)
  DustLedger: new card Sphere recorded
  UnlockTracker: second SSR reached -> Fortune page unlocked
pull 6: SR Star
  PityTracker: 1 pull(s) since last SSR
  DustLedger: duplicate Star -> +15 dust (total 17)
HistoryLog entries: 3 (detached before pull 4)
final dust: 17, unique cards: 4
```

This is a proof of concept, not the real draw math: the six cards are a script, and no
random numbers or pity probability are used. The real game in `class-06` keeps those rules.

## Why it is useful and what it costs

- **Decoupling:** `GachaMachine` never mentions a concrete observer, so a new feature can be
  added by subscribing a new class.
- **Runtime flexibility:** observers can be added and removed after the subject exists.
- **Cost:** the subject must remember its observers (leaking if they are never removed),
  notification order is uncontrolled, and one slow observer delays the rest. With many
  observers and cross-thread events a proper event bus or reactive stream is a better tool.

In the final project this same shape would let the UI, the save, the history and the pity
counter each react to one `pull` event instead of being called together inside `pull()`.

## Files

| File | What it is |
| --- | --- |
| [`SAM_CLASS_09_OBSERVER.java`](SAM_CLASS_09_OBSERVER.java) | Self-contained Observer POC: subject, observer interface, four concrete observers, main demo. |
