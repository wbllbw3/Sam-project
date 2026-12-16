# Class 08 — Design patterns, the three categories, and Singleton

The questions from the board, answered in my own words, plus two runnable files that show the
Singleton pattern and the Strategy pattern: `SAM_CLASS_08_SINGLETON.java` and
`SAM_CLASS_08_SINGLETON.ts`.

```bash
cd class-08
javac -encoding UTF-8 SAM_CLASS_08_SINGLETON.java && java SAM_CLASS_08_SINGLETON   # Java 21
node SAM_CLASS_08_SINGLETON.ts                                                     # Node 23+
```

Both print the same thing:

```text
same object: true
single cost: 1, ten cost: 10
lazy holder same object: true
classic pity at 40/41/65: 20/24/1000
flat pity at 40/41/65: 20/20/1000
```

## 1) What is a design pattern?

A design pattern is a **named, reusable solution to a problem that keeps coming back in object
design**. It is not a finished algorithm or a library you drop in: it is a description of the
roles, the way they collaborate, and the trade-offs that come with that arrangement. The GoF
book (Gamma, Helm, Johnson, Vlissides, *Design Patterns*, 1994) describes twenty-three of them
and gives each one four parts:

- a **name** — so a team can say "make that a Strategy" and mean the same thing;
- the **problem** — the situation where the pattern applies;
- the **solution** — the roles and their relationships (not finished code);
- the **consequences** — what it buys you and what it costs.

Two things it is not. It is not an **algorithm** — an algorithm is a recipe of exact steps;
a pattern is a shape of design that can be implemented in any language. And it is not a target
you tick off: patterns are a vocabulary for problems you already have. Reaching for one before
the problem exists is how code grows layers it does not need.

## 2) What are the 3 categories of design patterns?

The GoF splits the twenty-three into three groups by **what kind of problem they solve**:

| Category | What it deals with | Classic examples |
| --- | --- | --- |
| **Creational** | how objects are created, composed and represented — so the code is not tied to concrete classes | Singleton, Factory Method, Abstract Factory, Builder, Prototype |
| **Structural** | how classes and objects are assembled into larger structures that stay flexible and efficient | Adapter, Decorator, Facade, Composite, Proxy, Bridge, Flyweight |
| **Behavioral** | how objects talk to each other and how responsibility and algorithms are distributed | Observer, Strategy, Command, Iterator, Template Method, State, Visitor |

A quick way to remember: **Creational = making things, Structural = arranging things,
Behavioral = how things communicate**. Singleton is **Creational** — it is about controlling
how an object comes into being.

## 3) What is the Singleton pattern?

**Intent:** ensure a class has only **one instance**, and give a **single global point of
access** to it.

In Java the recipe is three parts: a **private constructor** (so nobody can call `new`), a
**private static field** holding the one instance, and a **public static accessor** that returns
it. The eager version is safe for free — the JVM makes class initialisation thread-safe:

```java
class GameConfig {
    private static final GameConfig INSTANCE = new GameConfig();
    private final int singleCost = 1, tenCost = 10;

    private GameConfig() { }                 // nobody outside can call new

    static GameConfig getInstance() { return INSTANCE; }

    int singleCost() { return singleCost; }
    int tenCost() { return tenCost; }
}
```

```java
GameConfig a = GameConfig.getInstance();
GameConfig b = GameConfig.getInstance();
System.out.println(a == b);      // true - the same object
```

The demo prints `same object: true`, then shows the **lazy holder** variant: the instance is
created on the first call, still without a lock, because the JVM initialises the nested
`Holder` class on first use. (The classic lazy version — null check, then `synchronized` with
double-checked locking — needs a `volatile` field to be correct; the holder idiom avoids that
whole conversation.)

Where Singleton earns its keep: a genuinely single shared thing — a process-wide
configuration, one logger, one connection pool. Where it hurts:

- **It is global state.** Anything can reach it, so it becomes a hidden dependency and makes
  code hard to test in isolation — every test shares the one instance.
- **It is hard to replace.** Callers depend on the concrete class, which is the opposite of
  what dependency inversion asks for; injecting an object (even one you *do* create once) is
  usually better than a `getInstance()` call inside the code.
- **It is not "use once".** Code that needs one object for the whole run can often just create
  one object and pass it around; the pattern is for when the *class* itself must guarantee
  uniqueness.
- In Java, serialization/reflection can create extra instances unless you handle it; an `enum`
  singleton (`enum Config { INSTANCE; }`) sidesteps both.

In a JavaScript project the question barely arises the same way: an **ES module is already a
singleton** — it is evaluated once and every import gets the same exports. So exporting one
state object is the idiomatic Singleton, with no class machinery at all.

### How it touches my project

- The final build (`class-06/`) is one file: the whole app state is a single object (`state`)
  and the save lives under one `localStorage` key — that is the "one shared thing" Singleton is
  meant for, done with a module-level object rather than a class.
- The **fortune simulation** deliberately does **not** use a global random source: each run is
  given its own seeded generator (`mulberry32(seed)`), so a run is reproducible and independent.
  That is the opposite of a Singleton, and it is the right call for testable math (see class 07,
  D — dependency inversion).
- Teaching demo: `SAM_CLASS_08_SINGLETON.java` (eager + lazy-holder) and
  `SAM_CLASS_08_SINGLETON.ts` (lazy static instance).

## 4) What's the importance of abstraction in design patterns?

Abstraction is the **substrate** every design pattern is built on. A pattern is essentially a
named arrangement of abstractions: it hides *what changes* behind a stable boundary and lets
the rest of the program depend only on that boundary.

Why it matters:

- **Decoupling.** The caller depends on an interface or abstract class, not a concrete class.
  Strategy hides the algorithm of pity calculation; Factory hides which concrete card is
  built; Observer hides who listens. Change the detail, the rest does not care.
- **Substitution and reuse.** Because callers only know the contract, any conforming
  implementation can be plugged in — the same reason the Liskov substitution principle exists
  (class 07). That is what makes the Strategy demo's `PityMeter` work with `ClassicPity` or
  `FlatPity` without an `if`.
- **Managing complexity.** Abstraction holds the essential and pushes the detail down a layer.
  A Facade gives one simple entry point to a subsystem; an Adapter converts one interface to
  another; an abstract class captures the invariant part of a family and leaves the varying
  steps as abstract methods (Template Method).
- **A shared vocabulary.** Naming an abstraction ("this is a Strategy") lets a team discuss a
  design without re-explaining every line (see question 1).

The trade-off: every abstraction adds indirection, and an abstraction that hides a detail
someone *does* need (leaky abstraction) or that has only one fixed implementation is cost
without benefit. The right granularity is the one where the thing behind it actually varies.

## 5) What are the tools for abstraction in OOP (say Java)?

Java gives several levels of abstraction, from coarse to fine:

| Tool | What it abstracts | Example |
| --- | --- | --- |
| **Encapsulation** (private / protected / public, getters and setters) | internal state and representation | `Deck` keeps its counters private; callers use methods |
| **Methods** | implementation of an operation | `draw()` hides the retry loop; the caller sees one card |
| **Abstract classes** | the common part of a family, leaving hooks | `abstract class Animal` with a concrete helper and an abstract `sound()` |
| **Interfaces** | a capability or contract, with no implementation | `interface Rarity { int dust(); }`, `PityStrategy` |
| **Inheritance** (`extends` / `implements`) | reuse a design and satisfy a type | `Cat extends Animal` |
| **Polymorphism** | which concrete method runs is decided by the object | `Animal a = new Cat(); a.sound();` |
| **Generics** | the type is a parameter, not hard-coded | `List<Card>`, `Map<String, Integer>` |
| **Lambdas / functional interfaces** (Java 8+) | a block of behaviour as a value | `Runnable`, `Comparator<Card>`, `Function` |
| **Packages / modules** (Java 9+ `module-info`) | a group of classes exposed as one unit | hide `internal` packages behind an exported API |
| **Annotations / reflection** | metadata handled by the runtime or a framework | `@Override`, DI containers |

The two most-used in design patterns are the **interface** (a pure contract, so any
implementation can be substituted) and the **abstract class** (a partial implementation that
lets subclasses fill in the gaps, e.g. Template Method). In the project this shows up as
`interface Rarity`/`PityStrategy` and `abstract class Animal` in the class-07 demos.

## 7) What are the Singleton Pattern key characteristics (in the code)?

The code signature of a Singleton has three mandatory parts, and a few optional ones:

1. **A private constructor** — `private GameConfig() { }` — so no outside code can call `new`.
2. **A private static field** holding the single instance — `private static final GameConfig
   INSTANCE = new GameConfig();` (eager) or `private static GameConfig instance;` (lazy).
3. **A public static accessor** — `static GameConfig getInstance()` — returning that field and
   creating it on first use in the lazy variant.
4. **The class is final** (or the constructor is protected) in practice, to stop subclassing
   from creating another path to a second instance.
5. **Thread-safe creation** if lazy: either `synchronized` with a `volatile` field
   (double-checked locking), or the holder idiom (`Holder.INSTANCE`, initialised by the class
   loader on first use), or an enum singleton (`enum Config { INSTANCE; }`) which the JVM also
   protects against reflection and serialization.
6. **Client code never stores its own copy** — it always calls `getInstance()`, so everyone
   sees the same object. The demo proves it with identity: `a == b` is `true`.

## 8) "He downplayed humanity's extinction risk to under 10% and noted that no unreleased systems are too dangerous to debut."

This is a reading of recent AI-safety coverage, not a technical design question. The 60
Minutes interview (December 2026) has Anthropic's Dario Amodei putting the extinction risk
"much lower" than the "more than 10%" his researcher Evan Hubinger gave on the same programme.
The sentence bundles two claims: a *number* about long-term risk, and a *judgement* that none
of the systems being built are too dangerous to release.

My take, as a student and not an expert in AI risk:

- **A single percentage is not a plan.** "Under 10%" is an opinion from one person, not a
  measurement; it cannot be audited and gives no threshold for action. The useful part is the
  second half — a decision rule: if evaluation shows unacceptable capability, do not deploy,
  regardless of the number.
- **"No unreleased system is too dangerous to debut" is a strong claim, not a proof.** A system
  that could act covertly or violate its own constraints is exactly the kind of thing a release
  gate exists for. Saying none of them crosses the line is a claim that should rest on
  published evaluations, not on confidence.
- **There is a conflict of interest worth naming.** The same people whose funding and
  valuations depend on release are also the ones estimating risk. That is why independent
  evaluation, published model reports, and regulation matter more than a CEO's gut number.
- **The honest answer to the question is "I don't know the true probability."** I would rather
  claim ignorance about a precise figure than repeat one. What I can say: the
  irreversible/global nature of the worst outcome means we should be cautious with the
  *actions*, even if the exact probability is unknown — the same logic as not relying on an
  untested assumption in code.

## 9) What is an Architectural Pattern?

An **architectural pattern** is a reusable, high-level template for the overall organization of
a software system: what the main components are, what each is responsible for, and how they
communicate. It is bigger in scope than a design pattern — a design pattern talks about classes
and objects, an architectural pattern talks about the whole system or a major subsystem, and it
shapes qualities like scalability, maintainability, security and deployment.

- It describes components, connectors and constraints. For example, **layered architecture**
  says layers may only call downward; **client–server** says one side requests and the other
  answers.
- Common examples: **MVC** (and MVP/MVVM), **Layered / N-tier**, **Client–Server**,
  **Microservices**, **Event-driven / publish–subscribe**, **Pipe-and-filter**, **Broker**,
  **Hexagonal / ports and adapters**, **CQRS**.
- It is not a framework or code. Spring MVC may implement the MVC pattern, but the pattern is
  the shape of responsibilities, not the library.
- Architecture and design patterns work together: MVC sets the skeleton; Strategy, Observer or
  Composite fill in the local collaborations inside it.
- Every one has a cost: layers add indirection; microservices add operational complexity; MVC
  can grow a "fat controller" or an anemic model.

In my project, `class-06/SAM_CLASS_06_GACHA.html` is a single file, but it still has this shape:
a state/data part (`state`, `save`/`load`), a rules part (pull, pity, dust, simulation), a
rendering part (`renderAll`, `renderResults`, ...), and an input/flow part (event listeners,
`switchTab`, modals). That is a small layered arrangement — the same idea of assigning
responsibilities to layers.

## 10) What is MVC?

**MVC (Model–View–Controller)** is an architectural pattern that separates three
responsibilities:

- **Model** — the data and business rules. It stores state, enforces rules (cost, pity, dust),
  and may notify observers when data changes. It should not know how it is displayed.
- **View** — the presentation. It renders the model into what the user sees (HTML/DOM, SVG,
  text) and does not decide business rules.
- **Controller** — input handling and flow. It receives user actions (click Pull, switch tab,
  open settings), calls the model, and chooses/updates the view.

Why it is useful: separation of concerns, the model can be tested without a UI, the same model
can have several views, and UI changes stay local. Costs: more indirection for tiny apps, the
controller can become "fat", and in many frameworks the boundaries blur.

In `class-06`, mapped roughly:

- Model: `state`, `save()`/`load()`, `pull()`, the pity calculation, the fortune simulation.
- View: `renderAll()`, `renderStats()`, `renderResults()`, `renderCollection()`,
  `renderFortune()`, `applyI18n()`.
- Controller: the click handlers on the buttons, `switchTab()`, `enterGame()`, `openSettings()`.

## 11) What part of Strategy Pattern leads to MVC?

Two connected ideas in Strategy lead toward MVC:

1. **Encapsulate the part that varies.** Strategy puts a swappable algorithm behind an
   interface and keeps the context stable. At system scale the same move separates *input and
   flow* (what varies with user interaction) from *data* and *rendering*.
2. **Context delegates to an interface instead of hard-coding.** In the classic description of
   MVC (Smalltalk MVC), the **Controller is a strategy for the View**: the view delegates the
   handling of user input to a controller object, so a different controller can be plugged in
   without changing the view. The view is the context; the controller is the interchangeable
   strategy; the model stays independent and notifies views (that notification is Observer).

So the direct link is "a controller is a strategy for a view". More broadly MVC is what you get
when you apply Strategy (separate policy/behaviour from context), Observer (model notifies
views) and Composite (view hierarchy) together at the architectural level.

## Extra) What do you find interesting in the Strategy Pattern? (earlier slide)

Strategy defines a **family of algorithms**, encapsulates each one, and makes them
interchangeable. The context (`PityMeter`) holds a `PityStrategy` reference and delegates to
it; the caller picks which strategy to pass in.

What I find most interesting:

- **Composition replaces conditional logic.** Instead of `if (mode == "classic") ... else
  if (mode == "flat") ...` inside the meter, the choice is an object. Adding a third pity
  curve means adding a class, not editing the meter — open/closed in action (class 07).
- **The algorithm can change at runtime.** The strategy is a field, not a hard-wired subclass,
  so the same `PityMeter` can be switched from classic to flat between runs, or a test can
  inject a fake strategy with fixed numbers. This is the same seam as dependency injection.
- **Each algorithm is independently testable.** `ClassicPity` and `FlatPity` can be tested in
  isolation, without constructing a game or mocking anything else.
- **In modern languages a strategy is often just a function.** In Java a `PityStrategy` with
  one method is a functional interface and can be a lambda; in JavaScript an object or a
  function value serves the same role. The pattern is about the *idea* — a swappable
  behaviour — not about a class hierarchy.
- **The cost is real.** Every strategy adds a type and indirection; for two simple branches a
  plain `if` is more readable, and someone still has to choose the strategy (often a Factory
  or the composition root). When the choice itself varies a lot, the pattern can become a
  layer of ceremony.

In the project, the pity rule is a single function today, so I did not add strategies to
`class-06`. But the same shape is already there in the **random source**: the draw/simulation
takes a generator (`mulberry32(seed)` vs `Math.random`), which is exactly a swappable
algorithm. If the game ever had multiple pity modes, `PityStrategy` is the clean way to add
them.

## Files

| File | What it is |
| --- | --- |
| [`SAM_CLASS_08_SINGLETON.java`](SAM_CLASS_08_SINGLETON.java) | Java Singleton: eager instance and initialization-on-demand holder, same identity printed. |
| [`SAM_CLASS_08_SINGLETON.ts`](SAM_CLASS_08_SINGLETON.ts) | The same demo in TypeScript (private constructor, static accessor). |

`*.class` files are build output and are git-ignored. The TypeScript file runs directly on
Node 23+ by stripping types; it avoids parameter properties and enums, which that mode does not
support.
