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

// S: the pity rule answers one question and knows nothing else.
const pity = new PityRule();
console.log(
  `pity: pull 40 -> ${pity.permille(39)}/1000, pull 41 -> ${pity.permille(40)}/1000, ` +
    `pull 65 -> ${pity.permille(64)}/1000`
);

// O: a new rarity would be a new class; the payout never changes.
const payout = new DustPayout();
console.log(`dust payout for SSR + SR + R + UR: ${payout.total([new SSR(), new SR(), new R(), new UR()])}`);
