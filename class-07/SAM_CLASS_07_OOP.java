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
    }
}
