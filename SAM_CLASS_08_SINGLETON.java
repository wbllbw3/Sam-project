// Class 08 - design patterns, the three categories, and the Singleton pattern.
//
// The Singleton demo. A class with a private constructor and one shared
// instance, reached through a static accessor.

class GameConfig {
    // Eager: the instance is created when the class is first loaded. The JVM
    // guarantees class initialisation is thread-safe, so no locking is needed.
    private static final GameConfig INSTANCE = new GameConfig();

    private final int singleCost = 1;
    private final int tenCost = 10;

    private GameConfig() { }               // nobody outside can call new

    static GameConfig getInstance() { return INSTANCE; }

    int singleCost() { return singleCost; }

    int tenCost() { return tenCost; }
}

// Lazy variant with the "initialization-on-demand holder" idiom: the instance
// is created on the first call to getInstance(), still without locks, because
// the holder class is initialised on first use.
class LazyConfig {
    private LazyConfig() { }

    private static final class Holder {
        private static final LazyConfig INSTANCE = new LazyConfig();
    }

    static LazyConfig getInstance() { return Holder.INSTANCE; }
}

// Question 8: Strategy. The pity curve is a family of algorithms behind one
// interface, so the meter accepts either without if/else branching.
interface PityStrategy {
    int permille(int sinceSsr);
}

class ClassicPity implements PityStrategy {
    public int permille(int sinceSsr) {
        if (sinceSsr < 40) return 20;
        if (sinceSsr >= 64) return 1000;
        return 20 + (sinceSsr - 39) * 4;
    }
}

class FlatPity implements PityStrategy {
    public int permille(int sinceSsr) {
        return sinceSsr >= 64 ? 1000 : 20;
    }
}

class PityMeter {
    private final PityStrategy strategy;

    PityMeter(PityStrategy strategy) { this.strategy = strategy; }

    int rateAt(int sinceSsr) { return strategy.permille(sinceSsr); }
}

public class SAM_CLASS_08_SINGLETON {

    public static void main(String[] args) {
        GameConfig a = GameConfig.getInstance();
        GameConfig b = GameConfig.getInstance();
        System.out.println("same object: " + (a == b));
        System.out.println("single cost: " + a.singleCost() + ", ten cost: " + a.tenCost());

        // new GameConfig();   // does not compile - the constructor is private

        LazyConfig c = LazyConfig.getInstance();
        LazyConfig d = LazyConfig.getInstance();
        System.out.println("lazy holder same object: " + (c == d));

        // Strategy: swap the algorithm, the meter stays the same.
        PityMeter classic = new PityMeter(new ClassicPity());
        PityMeter flat = new PityMeter(new FlatPity());
        System.out.println("classic pity at 40/41/65: " + classic.rateAt(39) + "/"
                + classic.rateAt(40) + "/" + classic.rateAt(64));
        System.out.println("flat pity at 40/41/65: " + flat.rateAt(39) + "/"
                + flat.rateAt(40) + "/" + flat.rateAt(64));
    }
}
