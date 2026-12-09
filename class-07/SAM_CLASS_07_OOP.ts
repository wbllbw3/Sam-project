/*
 * NE2303 - Class 07 (TypeScript mirror)
 * Sam / 202384014099
 *
 * The same answers as SAM_CLASS_07_OOP.java, written in the language my
 * project actually uses. The difference worth noticing: TypeScript keeps the
 * types only while it checks the file - they are erased before it runs - while
 * Java keeps them in the compiled class files.
 *
 * Run:  node SAM_CLASS_07_OOP.ts      (Node 23+ strips the types on the fly)
 */

// The contract. In TypeScript an interface is pure shape: no code at all.
interface Jumpable {
  doJump(): void;
}

// A partly finished blueprint: fixed state, one finished method, one abstract.
abstract class Animal {
  protected readonly name: string;

  constructor(name: string) {
    this.name = name;
  }

  getName(): string {
    return this.name;
  }

  abstract sound(): string; // subclasses must answer this

  describe(): string {
    return `${this.getName()} says ${this.sound()}`;
  }
}

class Cat extends Animal implements Jumpable {
  constructor(name: string) {
    super(name);
  }

  sound(): string {
    return "meow";
  }

  doJump(): void {
    console.log(`${this.getName()} jumps onto the desk.`);
  }
}

// Same shape as the deck in my gacha project: private counters plus the
// methods that are allowed to change them.
class Deck {
  private pullsLeft: number;
  private sinceSsr: number = 0;

  constructor(pullsLeft: number) {
    this.pullsLeft = pullsLeft;
  }

  canPull(cost: number): boolean {
    return this.pullsLeft >= cost;
  }

  spend(cost: number): void {
    if (!this.canPull(cost)) throw new Error("not enough pulls");
    this.pullsLeft -= cost;
    this.sinceSsr += cost;
  }

  getPullsLeft(): number {
    return this.pullsLeft;
  }

  getSinceSsr(): number {
    return this.sinceSsr;
  }
}

// ---------------------------------------------------------------- question 5
// The three "has-a" links, strongest last. The difference is ownership.

class Card {
  readonly name: string;
  readonly rarity: string;

  constructor(name: string, rarity: string) {
    this.name = name;
    this.rarity = rarity;
  }

  toString(): string {
    return `${this.rarity} ${this.name}`;
  }
}

// Composition: the pool builds its own cards in its constructor and owns them.
class Pool {
  private readonly cards: Card[];

  constructor() {
    this.cards = [new Card("Cube", "SSR"), new Card("Star", "SR"), new Card("Circle", "R")];
  }

  card(index: number): Card {
    return this.cards[index];
  }

  size(): number {
    return this.cards.length;
  }
}

// Aggregation: it is handed cards that already exist; it does not own them.
class CardCollection {
  private readonly cards: Card[] = [];

  add(card: Card): void {
    this.cards.push(card);
  }

  size(): number {
    return this.cards.length;
  }

  names(): string {
    return this.cards.map((card) => card.name).join(", ");
  }
}

// Association: the weakest link - a reference between two independent objects.
class Player {
  private readonly name: string;
  private rival: Player | null = null;

  constructor(name: string) {
    this.name = name;
  }

  setRival(other: Player): void {
    this.rival = other;
  }

  getRivalName(): string {
    return this.rival ? this.rival.name : "none";
  }
}

// ---------------------------------------------------------------- question 6
// S: this class has one reason to change - the pity curve. No drawing, no
// printing, no saving.
class PityRule {
  static readonly BASE = 20;        // 2.0 % per card
  static readonly SOFT_START = 41;  // first pull with the bonus
  static readonly HARD = 65;        // guaranteed

  permille(sinceSsr: number): number {
    const pull = sinceSsr + 1;
    if (pull >= PityRule.HARD) return 1000;
    if (pull < PityRule.SOFT_START) return PityRule.BASE;
    return Math.min(1000, PityRule.BASE + 4 * (pull - PityRule.SOFT_START + 1));
  }
}

// O: the extension point is a new class. A new rarity never edits DustPayout.
interface Rarity {
  dust(): number;
}

class R implements Rarity {
  dust(): number { return 2; }
}

class SR implements Rarity {
  dust(): number { return 15; }
}

class SSR implements Rarity {
  dust(): number { return 60; }
}

// A fourth rarity, added later: three lines, and DustPayout never changes.
class UR implements Rarity {
  dust(): number { return 150; }
}

class DustPayout {
  total(batch: Rarity[]): number {
    return batch.reduce((sum, rarity) => sum + rarity.dust(), 0);
  }
}

// Two objects of the same class, each with its own state.
const tom = new Cat("Tom");
const mimi = new Cat("Mimi");

// Polymorphism: the array is typed Animal[], the objects answer as Cats.
const animals: Animal[] = [tom, mimi];
for (const animal of animals) console.log(animal.describe());

// The interface is a second way to look at the same object.
const jumper: Jumpable = tom;
jumper.doJump();

console.log("tom and mimi are two objects of the class Cat.");
console.log(`tom === mimi -> ${tom === mimi} (different identity)`);

const deck = new Deck(1000);
deck.spend(10);
deck.spend(1);
console.log(`deck: ${deck.getPullsLeft()} pulls left, ${deck.getSinceSsr()} since the last SSR`);
console.log(`deck.canPull(1000) -> ${deck.canPull(1000)}`);

// Composition: the pool creates the cards, so the cards are part of it.
const pool = new Pool();
console.log(`pool owns ${pool.size()} cards: ${pool.card(0)}, ${pool.card(1)}, ${pool.card(2)}`);

// Aggregation: the collection is handed cards that already exist.
const mine = new CardCollection();
mine.add(pool.card(0));
mine.add(pool.card(1));
console.log(`collection holds ${mine.size()} cards: ${mine.names()} (it did not create them)`);

// Association: two players know each other; neither owns the other.
const sam = new Player("Sam");
const eric = new Player("Eric");
sam.setRival(eric);
console.log(`sam's rival: ${sam.getRivalName()} (a reference, not a part)`);
console.log(`eric's rival: ${eric.getRivalName()} (the link can be one-way)`);

// L: the subtype must work wherever the parent is expected. Square/Rectangle
// is the classic counter-example: setWidth is supposed to leave height alone.
class Rectangle {
  protected width = 0;
  protected height = 0;

  setWidth(width: number): void { this.width = width; }

  setHeight(height: number): void { this.height = height; }

  area(): number { return this.width * this.height; }
}

class Square extends Rectangle {
  setWidth(width: number): void { this.width = width; this.height = width; }

  setHeight(height: number): void { this.width = height; this.height = height; }
}

// The version that keeps the promise: no setters, so area() is all a caller
// is allowed to assume.
abstract class Shape {
  abstract area(): number;
}

class FixedRect extends Shape {
  private readonly width: number;
  private readonly height: number;

  constructor(width: number, height: number) {
    super();
    this.width = width;
    this.height = height;
  }

  area(): number { return this.width * this.height; }
}

class FixedSquare extends Shape {
  private readonly side: number;

  constructor(side: number) {
    super();
    this.side = side;
  }

  area(): number { return this.side * this.side; }
}

// I: a fat interface forces a headless bot to stub methods it never calls.
interface Pulls { pull(): number; }
interface Saves { toJson(): string; }
interface Renders { render(): string; }

class HeadlessBot implements Pulls {
  private drawn = 0;

  pull(): number { return ++this.drawn; }
}

// D: the policy (what a save file means) must not depend on the detail (how a
// browser stores it). The detail sits behind an abstraction.
interface Store {
  write(text: string): void;
  read(): string;
}

class MemoryStore implements Store {
  private data = "";

  write(text: string): void { this.data = text; }

  read(): string { return this.data; }
}

// Stands in for localStorage: same interface, different details.
class NamespacedStore implements Store {
  private readonly inner: Store;

  constructor(inner: Store) { this.inner = inner; }

  write(text: string): void { this.inner.write("sam_gacha|" + text); }

  read(): string {
    const raw = this.inner.read();
    const bar = raw.indexOf("|");
    return bar < 0 ? "" : raw.slice(bar + 1);
  }
}

// The policy: version prefix and parsing. It names Store, never localStorage.
class SaveService {
  private readonly store: Store;

  constructor(store: Store) { this.store = store; }

  save(json: string): void { this.store.write("v3|" + json); }

  load(): string {
    const raw = this.store.read();
    const bar = raw.indexOf("|");
    return bar < 0 ? "" : raw.slice(bar + 1);
  }
}

// S: the pity rule answers one question and knows nothing else.
const pity = new PityRule();
console.log(
  `pity: pull 40 -> ${pity.permille(39)}/1000, pull 41 -> ${pity.permille(40)}/1000, ` +
    `pull 65 -> ${pity.permille(64)}/1000`
);

// O: a new rarity would be a new class; the payout never changes.
const payout = new DustPayout();
console.log(`dust payout for SSR + SR + R + UR: ${payout.total([new SSR(), new SR(), new R(), new UR()])}`);

// L: the caller only knows Rectangle, and the subtype silently breaks it.
const square: Rectangle = new Square();
square.setWidth(5);
square.setHeight(4);
console.log(
  `square used as a rectangle: area ${square.area()}, the caller expected 20 -> ` +
    (square.area() === 20 ? "LSP holds" : "LSP broken")
);

// The fix: expose only the contract every subtype can honour.
const shapes: Shape[] = [new FixedRect(5, 4), new FixedSquare(5)];
const totalArea = shapes.reduce((sum, shape) => sum + shape.area(), 0);
console.log(`shapes area: ${totalArea} (no setter to betray the contract)`);

// I: the bot is not dragged into implementing methods it never calls.
const bot: Pulls = new HeadlessBot();
console.log(`headless bot pulls: ${bot.pull()}, ${bot.pull()} (implements Pulls only)`);

// D: the same policy driven by two different details. main is the composition
// root - the only place that decides which store is real.
const plain = new SaveService(new MemoryStore());
plain.save('{"pulls":970}');
const namespaced = new SaveService(new NamespacedStore(new MemoryStore()));
namespaced.save('{"pulls":970}');
console.log(`save via a memory store: ${plain.load()}`);
console.log(`save via a namespaced store: ${namespaced.load()} (the policy did not change)`);
