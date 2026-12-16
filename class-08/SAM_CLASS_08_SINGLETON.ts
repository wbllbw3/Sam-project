// Class 08 - the Singleton pattern in TypeScript.
// Same idea as SAM_CLASS_08_SINGLETON.java: a private constructor and one
// shared instance behind a static accessor.

class GameConfig {
  private static instance: GameConfig | null = null;

  private constructor() {
    // TypeScript checks `private`; at runtime in plain JS this is a soft guard.
  }

  static getInstance(): GameConfig {
    if (GameConfig.instance === null) {
      GameConfig.instance = new GameConfig();
    }
    return GameConfig.instance;
  }

  singleCost(): number { return 1; }

  tenCost(): number { return 10; }
}

// Question 8: Strategy. The pity curve is a family of algorithms behind one
// interface, so the meter accepts either without if/else branching.
interface PityStrategy {
  permille(sinceSsr: number): number;
}

class ClassicPity implements PityStrategy {
  permille(sinceSsr: number): number {
    if (sinceSsr < 40) return 20;
    if (sinceSsr >= 64) return 1000;
    return 20 + (sinceSsr - 39) * 4;
  }
}

class FlatPity implements PityStrategy {
  permille(sinceSsr: number): number {
    return sinceSsr >= 64 ? 1000 : 20;
  }
}

class PityMeter {
  private readonly strategy: PityStrategy;

  constructor(strategy: PityStrategy) { this.strategy = strategy; }

  rateAt(sinceSsr: number): number { return this.strategy.permille(sinceSsr); }
}

const a = GameConfig.getInstance();
const b = GameConfig.getInstance();
console.log(`same object: ${a === b}`);
console.log(`single cost: ${a.singleCost()}, ten cost: ${a.tenCost()}`);

console.log(`lazy holder same object: ${GameConfig.getInstance() === GameConfig.getInstance()}`);

// Strategy: swap the algorithm, the meter stays the same.
const classic = new PityMeter(new ClassicPity());
const flat = new PityMeter(new FlatPity());
console.log(`classic pity at 40/41/65: ${classic.rateAt(39)}/${classic.rateAt(40)}/${classic.rateAt(64)}`);
console.log(`flat pity at 40/41/65: ${flat.rateAt(39)}/${flat.rateAt(40)}/${flat.rateAt(64)}`);
