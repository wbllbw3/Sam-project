# Class 08 — Design patterns, the three categories, and Singleton

The questions from the board, answered in my own words, plus two runnable files that show the
Singleton pattern: `SAM_CLASS_08_SINGLETON.java` and `SAM_CLASS_08_SINGLETON.ts`.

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

## Files

| File | What it is |
| --- | --- |
| [`SAM_CLASS_08_SINGLETON.java`](SAM_CLASS_08_SINGLETON.java) | Java Singleton: eager instance and initialization-on-demand holder, same identity printed. |
| [`SAM_CLASS_08_SINGLETON.ts`](SAM_CLASS_08_SINGLETON.ts) | The same demo in TypeScript (private constructor, static accessor). |

`*.class` files are build output and are git-ignored. The TypeScript file runs directly on
Node 23+ by stripping types; it avoids parameter properties and enums, which that mode does not
support.
