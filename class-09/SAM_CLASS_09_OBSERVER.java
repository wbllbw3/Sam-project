import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Class 09 POC — the Observer pattern (Behavioral).
 *
 * <p>Study reference: the Observer chapter of
 * https://github.com/iluwatar/java-design-patterns
 * (a Weather subject with WeatherObserver, Orcs and Hobbits).
 *
 * <p>My own example: a gacha machine publishes each pull as a PullEvent.
 * Four observers react to it — pity, dust, history and unlocks — and the
 * machine never knows what any of them do. The script of cards is fixed so
 * the demo output is repeatable; the real game in class-06 generates cards
 * with random numbers instead.
 */
final class Card {
    enum Rarity { R, SR, SSR }

    private final String name;
    private final Rarity rarity;

    Card(String name, Rarity rarity) {
        this.name = name;
        this.rarity = rarity;
    }

    String name() { return name; }
    Rarity rarity() { return rarity; }
}

/** The one kind of event the subject publishes. */
record PullEvent(int pullNumber, Card card) {}

/** The observer contract: anything that wants pull events implements this. */
interface GachaObserver {
    void onPull(PullEvent event);
}

/** The subject: keeps a list of observers and notifies them after each pull. */
final class GachaMachine {
    private final List<GachaObserver> observers = new ArrayList<>();
    private final List<Card> script;
    private int pullNumber;

    GachaMachine(List<Card> script) {
        this.script = script;
    }

    void subscribe(GachaObserver observer) {
        observers.add(observer);
    }

    void unsubscribe(GachaObserver observer) {
        observers.remove(observer);
    }

    void draw() {
        Card card = script.get(pullNumber % script.size());
        pullNumber++;
        PullEvent event = new PullEvent(pullNumber, card);
        System.out.println("pull " + pullNumber + ": " + card.rarity() + " " + card.name());

        // Copy the list so an observer may unsubscribe during the notification
        // without causing a ConcurrentModificationException.
        for (GachaObserver observer : new ArrayList<>(observers)) {
            observer.onPull(event);
        }
    }
}

/** Counts pulls since the last SSR and resets when one arrives. */
final class PityTracker implements GachaObserver {
    private int sinceSsr;

    @Override
    public void onPull(PullEvent event) {
        if (event.card().rarity() == Card.Rarity.SSR) {
            System.out.println("  PityTracker: SSR -> pity resets (was " + sinceSsr + ")");
            sinceSsr = 0;
        } else {
            sinceSsr++;
            System.out.println("  PityTracker: " + sinceSsr + " pull(s) since last SSR");
        }
    }
}

/** Pays dust for duplicates; the first copy of a card is only recorded. */
final class DustLedger implements GachaObserver {
    private final Set<String> owned = new LinkedHashSet<>();
    private int dust;

    @Override
    public void onPull(PullEvent event) {
        Card card = event.card();
        if (owned.add(card.name())) {
            System.out.println("  DustLedger: new card " + card.name() + " recorded");
            return;
        }
        int gain = switch (card.rarity()) {
            case R -> 2;
            case SR -> 15;
            case SSR -> 60;
        };
        dust += gain;
        System.out.println("  DustLedger: duplicate " + card.name() + " -> +" + gain
                + " dust (total " + dust + ")");
    }

    int dust() { return dust; }
    int ownedCount() { return owned.size(); }
}

/** Keeps a text log of the pulls it was subscribed to. */
final class HistoryLog implements GachaObserver {
    private final List<String> lines = new ArrayList<>();

    @Override
    public void onPull(PullEvent event) {
        lines.add("#" + event.pullNumber() + " " + event.card().rarity() + " "
                + event.card().name());
        System.out.println("  HistoryLog: recorded pull #" + event.pullNumber());
    }

    int size() { return lines.size(); }
}

/** Unlocks the fortune page when a second SSR has been drawn. */
final class UnlockTracker implements GachaObserver {
    private int ssrCount;

    @Override
    public void onPull(PullEvent event) {
        if (event.card().rarity() != Card.Rarity.SSR) {
            return;
        }
        ssrCount++;
        if (ssrCount == 2) {
            System.out.println("  UnlockTracker: second SSR reached -> Fortune page unlocked");
        }
    }
}

public class SAM_CLASS_09_OBSERVER {
    public static void main(String[] args) {
        List<Card> script = List.of(
                new Card("Circle Dot", Card.Rarity.R),
                new Card("Star", Card.Rarity.SR),
                new Card("Cube", Card.Rarity.SSR),
                new Card("Circle Dot", Card.Rarity.R),   // duplicate -> dust
                new Card("Sphere", Card.Rarity.SSR),     // second SSR -> unlock
                new Card("Star", Card.Rarity.SR));       // duplicate -> dust

        GachaMachine machine = new GachaMachine(script);
        PityTracker pity = new PityTracker();
        DustLedger dust = new DustLedger();
        HistoryLog history = new HistoryLog();
        UnlockTracker unlock = new UnlockTracker();

        machine.subscribe(pity);
        machine.subscribe(dust);
        machine.subscribe(history);
        machine.subscribe(unlock);

        machine.draw();   // R
        machine.draw();   // SR
        machine.draw();   // SSR

        machine.unsubscribe(history);
        System.out.println("HistoryLog unsubscribed before pull 4");

        machine.draw();   // duplicate R
        machine.draw();   // second SSR
        machine.draw();   // duplicate SR

        System.out.println("HistoryLog entries: " + history.size() + " (detached before pull 4)");
        System.out.println("final dust: " + dust.dust() + ", unique cards: " + dust.ownedCount());
    }
}
