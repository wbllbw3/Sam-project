/*
 * NE2303 - Class 07 (TypeScript mirror)
 * Sam / 202384014099
 *
 * The same four answers as SAM_CLASS_07_OOP.java, written in the language my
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
