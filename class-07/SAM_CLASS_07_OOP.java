/*
 * NE2303 - Class 07
 * Sam / 202384014099
 *
 * The four questions from the board, in one runnable file:
 *   1) What is OOP?    -> interface + abstract class + inheritance below
 *   2) Typed language? -> every field, parameter and return type is declared
 *   3) What is a class?-> Animal, Cat and Deck are blueprints
 *   4) What is an object? -> `new Cat("Tom")` makes one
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
    }
}
