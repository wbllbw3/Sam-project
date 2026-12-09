/*
 * NE2303 - Class 07
 * Sam / 202384014099
 *
 * The questions from the board, in one runnable file:
 *   1) What is OOP?    -> interface + abstract class + inheritance below
 *   2) Typed language? -> every field, parameter and return type is declared
 *   3) What is a class?-> Animal, Cat and Deck are blueprints
 *   4) What is an object? -> `new Cat("Tom")` makes one
 *   5) Association / aggregation / composition -> Player, CardCollection, Pool
 *   6) S and O in SOLID -> PityRule (one job) and Rarity (extend, don't edit)
 *
 * Compile and run:  javac SAM_CLASS_07_OOP.java && java SAM_CLASS_07_OOP
 */

// A contract: "anything that can jump must implement doJump()".
// This is what the board called IJump. In Java an interface holds no state.
interface Jumpable {
    void doJump();
}

// An abstract class is a partly finished blueprint: it fixes the shared state
// (the name) and one method, and leaves sound() for the subclasses.
abstract class Animal {
    private final String name;          // encapsulation: state is private

    Animal(String name) {
        this.name = name;
    }

    String getName() {                  // the only way in from outside
        return name;
    }

    abstract String sound();            // each animal answers for itself

    String describe() {
        return getName() + " says " + sound();
    }
}

// A subclass fills in the missing piece and keeps the promise of the interface.
class Cat extends Animal implements Jumpable {
    Cat(String name) {
        super(name);
    }

    @Override
    String sound() {
        return "meow";
    }

    @Override
    public void doJump() {
        System.out.println(getName() + " jumps onto the desk.");
    }
}

// A second blueprint, this time with no inheritance at all: the same shape as
// the deck inside my gacha project - state (pulls left, pity counter) plus the
// methods that are allowed to change it.
class Deck {
    private int pullsLeft;
    private int sinceSsr;

    Deck(int pullsLeft) {
        this.pullsLeft = pullsLeft;
    }

    boolean canPull(int cost) {
        return pullsLeft >= cost;
    }

    void spend(int cost) {
        if (!canPull(cost)) {
            throw new IllegalStateException("not enough pulls");
        }
        pullsLeft -= cost;
        sinceSsr += cost;
    }

    int getPullsLeft() {
        return pullsLeft;
    }

    int getSinceSsr() {
        return sinceSsr;
    }
}

// ---------------------------------------------------------------- question 5
// The three "has-a" links, strongest last. The difference is ownership: who
// creates the other object, and what happens to it when this one is gone.

class Card {
    final String name;
    final String rarity;

    Card(String name, String rarity) {
        this.name = name;
        this.rarity = rarity;
    }

    @Override
    public String toString() {
        return rarity + " " + name;
    }
}

// Composition: the pool builds its own cards in its constructor and owns them.
// Drop the pool and the cards it made go with it - nobody else holds them.
class Pool {
    private final Card[] cards;

    Pool() {
        cards = new Card[]{
                new Card("Cube", "SSR"),
                new Card("Star", "SR"),
                new Card("Circle", "R")
        };
    }

    Card card(int index) {
        return cards[index];
    }

    int size() {
        return cards.length;
    }
}

// Aggregation: it holds cards that were built somewhere else. It does not
// create them and it does not own their lifetime - it only references them.
class CardCollection {
    private final java.util.List<Card> cards = new java.util.ArrayList<>();

    void add(Card card) {
        cards.add(card);
    }

    int size() {
        return cards.size();
    }

    String names() {
        StringBuilder sb = new StringBuilder();
        for (Card card : cards) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(card.name);
        }
        return sb.toString();
    }
}

// Association: the weakest link. A player may know a rival, but neither one
// was created by the other and either can disappear first.
class Player {
    private final String name;
    private Player rival;

    Player(String name) {
        this.name = name;
    }

    void setRival(Player other) {
        this.rival = other;
    }

    String getRivalName() {
        return rival == null ? "none" : rival.name;
    }
}

// ---------------------------------------------------------------- question 6
// S is about how many reasons a class has to change. This one has exactly one:
// the pity curve. It does not draw, does not print, does not save anything.

class PityRule {
    static final int BASE = 20;        // 2.0 % per card
    static final int SOFT_START = 41;  // first pull that gets the bonus
    static final int HARD = 65;        // guaranteed

    // sinceSsr = pulls since the last SSR, so the next pull is number sinceSsr + 1
    int permille(int sinceSsr) {
        int pull = sinceSsr + 1;
        if (pull >= HARD) return 1000;
        if (pull < SOFT_START) return BASE;
        return Math.min(1000, BASE + 4 * (pull - SOFT_START + 1));
    }
}

// O is about adding a case without editing the code that already works.
// Rarity is the extension point: a new rarity is a new class, and DustPayout
// below does not change a single line.
interface Rarity {
    int dust();
}

class R implements Rarity {
    public int dust() { return 2; }
}

class SR implements Rarity {
    public int dust() { return 15; }
}

class SSR implements Rarity {
    public int dust() { return 60; }
}

// A fourth rarity, added later. This is the whole extension: three lines, and
// DustPayout (written before UR existed) does not change.
class UR implements Rarity {
    public int dust() { return 150; }
}

class DustPayout {
    int total(java.util.List<Rarity> batch) {
        int sum = 0;
        for (Rarity rarity : batch) sum += rarity.dust();
        return sum;
    }
}

// ---------------------------------------------------------------- question 7
// L: a subtype must be usable wherever the parent type is expected, without
// surprising the caller. Square/Rectangle is the classic counter-example: the
// setter contract "setting the width does not change the height" is broken.

class Rectangle {
    protected int width, height;

    void setWidth(int width) { this.width = width; }

    void setHeight(int height) { this.height = height; }

    int area() { return width * height; }
}

class Square extends Rectangle {
    @Override
    void setWidth(int width) { this.width = width; this.height = width; }

    @Override
    void setHeight(int height) { this.width = height; this.height = height; }
}

// The version that keeps the promise: no setters, so the only thing a caller
// can assume is area() - which every subtype honours.
abstract class Shape {
    abstract int area();
}

class FixedRect extends Shape {
    private final int width, height;

    FixedRect(int width, int height) { this.width = width; this.height = height; }

    int area() { return width * height; }
}

class FixedSquare extends Shape {
    private final int side;

    FixedSquare(int side) { this.side = side; }

    int area() { return side * side; }
}

// I: a fat interface forces every implementer to carry methods it does not use.
// Splitting it lets a headless bot implement only what it needs.
interface Pulls {
    int pull();
}

interface Saves {
    String toJson();
}

interface Renders {
    String render();
}

class HeadlessBot implements Pulls {          // only Pulls: nothing to stub out
    private int drawn = 0;

    public int pull() { return ++drawn; }
}

// ---------------------------------------------------------------- question 8
// D: the policy (what a save file means) must not depend on the detail (how a
// browser stores it). The detail is hidden behind an abstraction, and the high
// level code is handed one instead of creating it.

interface Store {
    void write(String text);

    String read();
}

class MemoryStore implements Store {
    private String data = "";

    public void write(String text) { data = text; }

    public String read() { return data; }
}

// Stands in for localStorage: same interface, a different set of details.
class NamespacedStore implements Store {
    private final Store inner;

    NamespacedStore(Store inner) { this.inner = inner; }

    public void write(String text) { inner.write("sam_gacha|" + text); }

    public String read() {
        String raw = inner.read();
        int bar = raw.indexOf('|');
        return bar < 0 ? "" : raw.substring(bar + 1);
    }
}

// The policy: version prefix and parsing. It names Store, never localStorage.
class SaveService {
    private final Store store;

    SaveService(Store store) { this.store = store; }

    void save(String json) { store.write("v3|" + json); }

    String load() {
        String raw = store.read();
        int bar = raw.indexOf('|');
        return bar < 0 ? "" : raw.substring(bar + 1);
    }
}

public class SAM_CLASS_07_OOP {

    public static void main(String[] args) {
        // Objects: two instances of the same class, each with its own state.
        Cat tom = new Cat("Tom");
        Cat mimi = new Cat("Mimi");

        // Polymorphism: the loop only knows Animal, but each object answers
        // with its own sound().
        Animal[] animals = { tom, mimi };
        for (Animal animal : animals) {
            System.out.println(animal.describe());
        }

        // The interface is a second way to look at the same object.
        Jumpable jumper = tom;
        jumper.doJump();

        System.out.println("tom and mimi are two objects of the class Cat.");
        System.out.println("tom == mimi -> " + (tom == mimi) + " (different identity)");

        // A class with no inheritance, still object-oriented: the deck owns
        // its numbers and nobody else can write them.
        Deck deck = new Deck(1000);
        deck.spend(10);
        deck.spend(1);
        System.out.println("deck: " + deck.getPullsLeft() + " pulls left, "
                + deck.getSinceSsr() + " since the last SSR");
        System.out.println("deck.canPull(1000) -> " + deck.canPull(1000));

        // Composition: the pool creates the cards, so the cards are part of it.
        Pool pool = new Pool();
        System.out.println("pool owns " + pool.size() + " cards: " + pool.card(0)
                + ", " + pool.card(1) + ", " + pool.card(2));

        // Aggregation: the collection is handed cards that already exist.
        CardCollection mine = new CardCollection();
        mine.add(pool.card(0));
        mine.add(pool.card(1));
        System.out.println("collection holds " + mine.size() + " cards: " + mine.names()
                + " (it did not create them)");

        // Association: two players know each other; neither owns the other.
        Player sam = new Player("Sam");
        Player eric = new Player("Eric");
        sam.setRival(eric);
        System.out.println("sam's rival: " + sam.getRivalName()
                + " (a reference, not a part)");
        System.out.println("eric's rival: " + eric.getRivalName()
                + " (the link can be one-way)");

        // S: the pity rule answers one question and knows nothing else.
        PityRule pity = new PityRule();
        System.out.println("pity: pull 40 -> " + pity.permille(39) + "/1000, pull 41 -> "
                + pity.permille(40) + "/1000, pull 65 -> " + pity.permille(64) + "/1000");

        // O: a new rarity would be a new class; the payout never changes.
        java.util.List<Rarity> batch = new java.util.ArrayList<>();
        batch.add(new SSR());
        batch.add(new SR());
        batch.add(new R());
        batch.add(new UR());   // added after DustPayout was written
        System.out.println("dust payout for SSR + SR + R + UR: " + new DustPayout().total(batch));

        // L: the caller only knows Rectangle, and the subtype silently breaks it.
        Rectangle square = new Square();
        square.setWidth(5);
        square.setHeight(4);
        System.out.println("square used as a rectangle: area " + square.area()
                + ", the caller expected 20 -> " + (square.area() == 20 ? "LSP holds" : "LSP broken"));

        // The fix: expose only the contract every subtype can honour.
        Shape[] shapes = { new FixedRect(5, 4), new FixedSquare(5) };
        int totalArea = 0;
        for (Shape shape : shapes) totalArea += shape.area();
        System.out.println("shapes area: " + totalArea + " (no setter to betray the contract)");

        // I: the bot is not dragged into implementing methods it never calls.
        Pulls bot = new HeadlessBot();
        System.out.println("headless bot pulls: " + bot.pull() + ", " + bot.pull()
                + " (implements Pulls only)");

        // D: the same policy driven by two different details. main() is the only
        // place that knows which store is real - the composition root.
        SaveService plain = new SaveService(new MemoryStore());
        plain.save("{\"pulls\":970}");
        SaveService namespaced = new SaveService(new NamespacedStore(new MemoryStore()));
        namespaced.save("{\"pulls\":970}");
        System.out.println("save via a memory store: " + plain.load());
        System.out.println("save via a namespaced store: " + namespaced.load()
                + " (the policy did not change)");
    }
}
