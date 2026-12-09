# Class 07 — Objects, types and classes

The questions from the board, answered in my own words, plus two runnable files that show
each answer: `SAM_CLASS_07_OOP.java` (the shape drawn on the whiteboard — `IJump`, `Animal`,
`Cat`) and `SAM_CLASS_07_OOP.ts` (the same design in the language my project uses).

```bash
cd class-07
javac -encoding UTF-8 SAM_CLASS_07_OOP.java && java SAM_CLASS_07_OOP   # Java 21
node SAM_CLASS_07_OOP.ts                                               # Node 23+
```

Both print the same thing. The one deliberate difference is the identity operator: Java has
`==`, TypeScript has `===` (strict, no coercion), and each file uses its own language's spelling
— line 5 below is the only line that differs between the two runs.

```text
Tom says meow
Mimi says meow
Tom jumps onto the desk.
tom and mimi are two objects of the class Cat.
tom == mimi -> false (different identity)
deck: 989 pulls left, 11 since the last SSR
deck.canPull(1000) -> false
pool owns 3 cards: SSR Cube, SR Star, R Circle
collection holds 2 cards: Cube, Star (it did not create them)
sam's rival: Eric (a reference, not a part)
eric's rival: none (the link can be one-way)
pity: pull 40 -> 20/1000, pull 41 -> 24/1000, pull 65 -> 1000/1000
dust payout for SSR + SR + R + UR: 227
square used as a rectangle: area 16, the caller expected 20 -> LSP broken
shapes area: 45 (no setter to betray the contract)
headless bot pulls: 1, 2 (implements Pulls only)
save via a memory store: {"pulls":970}
save via a namespaced store: {"pulls":970} (the policy did not change)
```

## 1) What is OOP?

Object-oriented programming means the program is built out of **objects** — small things that
carry their own data *and* the operations on that data — instead of one long list of
instructions working on shared variables. You describe the kinds of things you have (classes),
then create as many of them as you need and let them talk to each other.

The part that matters is the four words that usually come with it:

| Word | What it means in practice | Where it is in the demo |
| --- | --- | --- |
| **Encapsulation** | state is private; outside code goes through methods | `Animal.name` is `private`, read through `getName()`; `Deck.pullsLeft` can only change through `spend()` |
| **Abstraction** | expose the *what*, hide the *how* | `interface Jumpable` promises `doJump()` and says nothing about how |
| **Inheritance** | share the common part, override the rest | `Cat extends Animal` keeps the name and `describe()`, replaces `sound()` |
| **Polymorphism** | one call, different behaviour per type | `Animal[] zoo; zoo[i].describe()` prints a cat or a dog without asking which |

The benefit I actually feel: the rules of the game live in one place. In this demo the deck
owns `pullsLeft` and `sinceSsr`, and `spend()` refuses to go below zero. Move those two numbers
out into plain globals that any function may write, and the invariant "pulls left never goes
negative, pity never counts a pull twice" stops being something the language helps me keep.
That is the trade OOP is asking for: a little ceremony, in exchange for one owner per rule.

## 2) What is a typed programming language?

A typed language gives every value, field, parameter and return value a **type**, and checks
those types *before* the program runs — at compile time, not at the moment the line executes.
A type is a promise about what a value can be and what you may do with it: `int` supports `+`,
`Cat` has `doJump()`, `string[]` has `.length`.

- **Java** checks at compile time *and* keeps the types in the `.class` file, so the runtime
  knows them too. `int x = "hi";` never becomes a running program.
- **JavaScript** is dynamically typed: any variable can hold anything, and a mistake surfaces
  at the moment it runs (`undefined.sound()` → `TypeError`), often only on the path the user
  happened to take.
- **TypeScript** is statically typed on top of JavaScript: the compiler (or the editor) checks
  the types, then **erases** them — the browser runs plain JavaScript. That is why
  `node SAM_CLASS_07_OOP.ts` can run the file without a build step.

What it buys: mistakes move from "the user finds it" to "the editor underlines it"; function
signatures document themselves; renaming a field is a safe refactor instead of a search; and
autocomplete knows what a `Deck` can do. What it costs: more ceremony, and generic or
union-heavy code can become a puzzle of its own.

One honest limit: types stop *shape* mistakes, not *thinking* mistakes. `number` will happily
hold a negative pull count — the guard for that is a runtime check (`canPull()`), not a type.

## 3) What is a class?

A class is a **blueprint**: it declares what data an object of that kind has (fields), what it
can do (methods), and how it is built (constructor). It also decides who may touch what
(`private`, `protected`, `public`) and whether it is complete or leaves work for subclasses
(`abstract`).

```java
abstract class Animal {          // partly finished: sound() is left to subclasses
    private final String name;   // every animal has one, nobody outside can write it
    Animal(String name) { this.name = name; }
    abstract String sound();
    String describe() { return getName() + " says " + sound(); }
}

class Cat extends Animal implements Jumpable {   // complete, and keeps two contracts
    Cat(String name) { super(name); }
    @Override String sound() { return "meow"; }
    @Override public void doJump() { ... }
}
```

The three things people mix up:

- **interface** — a contract only, no state, no code (in Java 8+ it may have default methods).
- **abstract class** — a contract *plus* the shared implementation; you cannot `new` it.
- **concrete class** — everything filled in; this is what you instantiate.

A class is not a value. `Cat` on its own does nothing; it only describes what a cat will be.

## 4) What is an object?

An object is **one instance** of a class: a real thing in memory, with its own copy of the
fields, its own identity, and a lifetime that starts at `new` and ends when nothing references
it any more.

```java
Cat tom  = new Cat("Tom");    // object #1
Cat mimi = new Cat("Mimi");   // object #2 — same class, different state
tom == mimi                   // false: different identity, even with equal fields
```

The mental split that finally made it click for me: **the class is what I write, the object is
what runs**. `Deck` is the blueprint with `pullsLeft` and `sinceSsr`; the `deck` I create in
`main` is the thing that actually counts down to 989. And in my gacha project, every card in
the history array is an object (`{ id, name, rarity, at }`), while `CARDS` — the table of
sixteen definitions — is closer to a class-level constant: data that describes the kinds, not
the things.

## 5) Association / Aggregation / Composition?

All three are "has-a" links between objects. They differ in **ownership**: who creates the
other object, and what happens to it when this one disappears. The quick test is: *if the
whole is gone, is the part still something other code may hold?*

| | Association | Aggregation | Composition |
| --- | --- | --- | --- |
| What it means | "knows about" / uses | "has a set of", parts built elsewhere | "owns", parts built by itself |
| Lifetime | fully independent | parts outlive the whole | parts die with the whole |
| Who creates the part | nobody in particular | somebody else | the whole |
| UML | plain line | hollow diamond | filled diamond |
| Everyday picture | a phone call between two people | a team roster | a heart inside a body |
| In the demo | `Player.rival` | `CardCollection` | `Pool` |

```java
class Pool {                        // composition: builds and owns its cards
    private final Card[] cards;
    Pool() { cards = new Card[]{ new Card("Cube", "SSR"), ... }; }
}

class CardCollection {              // aggregation: cards arrive from outside
    void add(Card card) { cards.add(card); }
}

class Player {                      // association: just a reference to a peer
    private Player rival;
    void setRival(Player other) { this.rival = other; }
}
```

Three questions that decide it in real code:

1. **Does the part make sense on its own?** A card does, a heart does not.
2. **Who creates it?** If the whole does, it is composition; if it arrives as a parameter or
   from a factory, it is aggregation or association.
3. **Can two wholes share the same part?** If yes, it cannot be composition — you cannot own
   something someone else also owns.

Why the vocabulary earns its place: lifetime decides who is responsible when something
breaks. In Java and JavaScript the garbage collector keeps an object alive while *anybody*
still references it, so a composition mistake quietly turns into a leak, and an aggregation
mistake turns into code holding a card that the pool already threw away. In C++ the same
distinction is written out loud: composition means my destructor deletes the parts.

The weakest cousin, for completeness: **dependency** — a method that takes another object as
a parameter, uses it for one call and forgets it. That is `Deck.spend(int)` taking a number:
no field, no lifetime, no arrow worth drawing.

How this shows up in my project: `CARDS` is class-level data (the sixteen definitions, like a
pool), every drawn card in `history` is a small value object that the stage, the collection
and the history view all read (aggregation in spirit), and the save object *composes* its
`stats` and `history` — they were created by it, and they mean nothing without it.

## 6) S and O in SOLID?

SOLID is five guidelines for code that survives being changed. S and O are the two about
**who owns a decision** and **how you add to it**.

### S — Single Responsibility

A class should have **one reason to change**, which usually means one group of people care
about it. The practical test: can I describe what it does without saying "and"?

- Bad: a `Game` class that rolls the drop, formats the result text *and* writes
  `localStorage`. Three reasons to change — the rate table, the wording, the save format —
  and a bug in the wording can break the save.
- Good: `PityRule` answers only "what is the SSR chance for the next pull", `formatResult`
  turns a batch into a string, `save` owns the storage keys. Each can be tested, replaced and
  read on its own.

In the demo, `PityRule.permille(sinceSsr)` returns a number and nothing else. It has no idea
the UI exists, so the pity curve can be checked with a loop:

```java
class PityRule {
    int permille(int sinceSsr) { ... }   // the only thing this class does
}
```

The honest caveat: SRP counts **reasons**, not lines. A 300-line renderer with one job is
fine; splitting by file size gives you twelve classes that each hold nothing.

### O — Open for extension, closed for modification

You should be able to add behaviour by **adding** code, not by editing code that already
works and is already tested. The classic smell is a `switch` or `if / else if` chain on a
type that grows:

```java
// closed in the wrong way: a new rarity edits this method, everywhere it is used
int dustOf(String rarity) {
    if (rarity.equals("R")) return 2;
    else if (rarity.equals("SR")) return 15;
    else if (rarity.equals("SSR")) return 60;
    return 0;
}
```

The demo replaces the chain with an extension point — a new rarity is a new class, and the
payout code is never touched:

```java
interface Rarity { int dust(); }

class UR implements Rarity {            // the "extension": three new lines, zero edits
    public int dust() { return 150; }
}

class DustPayout {
    int total(java.util.List<Rarity> batch) { ... }   // does not know the rarities
}
```

The honest caveat: OCP is a direction, not a law. For two cases a switch is cheaper and
clearer than a class hierarchy; polymorphism earns its keep when the same switch appears in
two or more places, or when the set of cases changes between releases. And "closed" never
means *never* edit — it means new features should not force edits to finished rules.

### How these two show up in my project

- The rate table, the pity curve and the ten-pull guarantee live in one place in the build, so
  tuning the numbers touches one function and nothing else (S, in practice).
- The save file is a version ladder: each new format adds one migration step instead of
  rewriting the parser (O, in practice — extend the ladder, do not edit the old rungs).
- Where the build *does* violate O: adding a fifth page would mean editing `switchTab` and
  the tab markup. That is a deliberate trade for a one-file, no-build project — the honest fix,
  if it grew, is a `PAGES` table so a page is data plus a render function.

## 7) L and I in SOLID?

### L — Liskov substitution

A subtype has to be usable everywhere the parent type is expected, without the caller
noticing. The formal version: a subtype may not **strengthen preconditions** (demand more
than the parent), may not **weaken postconditions** (promise less), and must keep the
parent's invariants.

The textbook break is a square that extends a rectangle. A rectangle promises *"setting the
width leaves the height alone"* — that is what makes `setWidth(5); setHeight(4)` mean a
5 × 4 area. A square cannot keep that promise and stay a square:

```java
Rectangle r = new Square();     // fine by the type system
r.setWidth(5);
r.setHeight(4);                 // the caller expects 20
System.out.println(r.area());   // 16 -> the promise was broken silently
```

The program still compiles, because the type system checks names, not promises. That is the
whole point of L: it is a contract argument, not a syntax argument.

How it shows up in real code — any of these means a subtype is lying:

- an inherited method that throws `UnsupportedOperationException` ("a penguin is a bird, but
  it will not fly");
- callers doing `if (x instanceof Square)` to repair behaviour — if the caller needs to know
  the subtype, substitution has already failed;
- a subclass that validates more than the parent (tighter preconditions).

The fix is usually to stop inheriting the state model, not to add checks. Two versions that
keep the promise: make the shared contract the only thing exposed, so the caller can rely on
nothing else —

```java
abstract class Shape { abstract int area(); }   // no setters, nothing to betray
```

— or keep the square as a factory over a rectangle (`Rectangle.of(5, 5)`) instead of a
subtype. My demo prints both sides: the broken one (`area 16 … LSP broken`) and the honest
one (`shapes area: 45`), where a `FixedRect` and a `FixedSquare` are interchangeable because
`area()` is all either of them promised.

One detail worth knowing: Java arrays are covariant (`Square[]` *is* a `Rectangle[]`) and
throw `ArrayStoreException` at runtime, while generics are invariant (`List<Square>` is not a
`List<Rectangle>`). Substitution, again, is about behaviour, not about what compiles.

### I — Interface segregation

No client should be forced to depend on methods it does not use. The smell is a fat interface
where a real implementer has to stub something out:

```java
interface GameUnit { void pull(); void render(); void save(); }

class HeadlessBot implements GameUnit {
    public void pull() { }
    public void render() { throw new UnsupportedOperationException(); }  // never used
    public void save()   { throw new UnsupportedOperationException(); }  // never used
}
```

The bot "is a" `GameUnit`, but only by lying twice, and now every caller of `render()` has to
remember that some units throw. Splitting the interface by *client* fixes it without changing
the bot at all: `Pulls`, `Saves`, `Renders`, and `HeadlessBot implements Pulls` — one method,
no stubs, and `render()` callers ask for `Renders` so they cannot be handed a bot by accident.
That is what the demo's last line shows: the bot only ever implements `Pulls`.

The caveat I would put in the exam: segregation is about clients, not about making every
interface one method long. A page of single-method interfaces is its own kind of noise, and
splitting a stable two-method interface because it *might* grow is premature. Split when a
stub has to throw, or when two groups of callers clearly use disjoint halves.

### How these two show up in my project

- **L, in practice:** the draw code never asks what kind of card it got. Cards differ by
  *data* (rarity, shape, dust value), not by behaviour, so swapping an SSR for an R cannot
  break the caller — nothing reads a field that only one rarity has. This is L satisfied by
  keeping the type simple rather than by inheritance. If I had written
  `class SSR extends Card` with an overridden `weight()`, substitution would still be fine as
  long as `weight()` kept meaning "this card's share of its rarity band" for every subtype.
- **I, in practice:** the final build has no god-object interface. The four page renderers take
  different inputs — `renderResults(cards, fresh)`, `renderHistory(state)`,
  `renderCollection(state)` — so the draw page is not forced to know what the fortune page
  needs. The one shared thing is the `state` object, but that is structural data passed by
  reference, not an interface with methods to stub.

## 8) D: Dependency Inversion?

High-level policy must not depend on low-level detail; both should depend on an abstraction, and
the abstraction must not be shaped by one particular detail.

Read the two halves separately, because they are different claims:

- **Direction.** `GameSave` (what a save means, how versions migrate) should not import
  `localStorage`. If it does, the browser is now part of my business logic, and that logic
  cannot run in Node, in a test, or on a machine where the API is blocked.
- **Ownership.** The interface must be written in the *policy's* vocabulary — `Store.read()`,
  `Store.write()` — not as a thin wrapper that exposes `localStorage`'s API. An interface called
  `LocalStorageLike` with eleven methods is just the detail wearing a hat.

The inversion is mechanical: the policy declares the interface it needs, and the detail
implements it. The dependency arrow now points *into* the policy instead of out of it:

```java
interface Store { void write(String text); String read(); }

class SaveService {                    // policy: names Store, never localStorage
    private final Store store;
    SaveService(Store store) { this.store = store; }   // injected, not created

    void save(String json) { store.write("v3|" + json); }
    String load() {
        String raw = store.read();
        int bar = raw.indexOf('|');
        return bar < 0 ? "" : raw.substring(bar + 1);
    }
}
```

The demo runs the same `SaveService` over a `MemoryStore` and over a `NamespacedStore` and gets
`{"pulls":970}` both times — the policy did not change, only the detail underneath it.

Where `new` is still allowed: **the composition root**. `main` (or the boot function) is the one
place that decides which concrete store is real. Inversion does not forbid instantiating anything;
it forbids the *middle* of the program from choosing its own dependencies.

Two clarifications I would want in an exam:

- **DIP is not dependency injection.** Injection is a technique (pass the object in); DIP is a
  rule about which way the arrows point. You can inject a concrete class and still violate DIP.
- **Do not invert everything.** An abstraction with exactly one implementation and no plausible
  second one is ceremony. Invert where the detail is volatile or untestable — the browser API,
  the clock, the network, the random source — and leave the arithmetic alone.

### How these two show up in my project

- **The RNG is already inverted, and it paid for itself.** The pull loop does not call
  `Math.random()` inline; it takes a generator (`rngDefault`, or `mulberry32(seed)` in the
  fortune simulation). That is DIP on the volatile detail "randomness": with a seeded generator
  the simulation is reproducible, and with a fake one a test can force an SSR on pull 1 without
  touching the rates.
- **The renderers take data, not sources.** `renderResults(cards, fresh)` receives a list; it does
  not read the save file itself. The page cannot depend on storage because it is never given it.
- **Where the build still violates D:** `save()` talks to `localStorage` directly, and the
  self-test works around it by wiping storage in the browser. The honest fix is the one in this
  exercise — a small `Store` with a memory implementation — and it is the refactor I would do
  first if the file had to grow to a second storage backend.

## Files

| File | What it is |
| --- | --- |
| [`SAM_CLASS_07_OOP.java`](SAM_CLASS_07_OOP.java) | The lecture's design in Java: interface, abstract class, inheritance, a `Deck` with private counters, and the three has-a links. |
| [`SAM_CLASS_07_OOP.ts`](SAM_CLASS_07_OOP.ts) | The same design and the same output in TypeScript, with the type annotations my project's language uses. |

`*.class` files are build output and are git-ignored.

## Where this touches the project

The final build (`class-06/`) is plain JavaScript, deliberately: one file, no build step. The
same ideas are already there without the keywords — the deck's counters live in one module and
are only changed by its own functions, and every card in history is an object with a fixed
shape. If I refactored it into modules, the honest next step would be exactly this exercise: a
`Deck` class holding the pity state, a `Card` type for the pool, and TypeScript to make the
save format a checked type instead of a shape I have to remember.
