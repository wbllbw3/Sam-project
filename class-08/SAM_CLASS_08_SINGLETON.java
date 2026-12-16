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
    }
}
