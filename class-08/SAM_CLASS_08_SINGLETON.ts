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

const a = GameConfig.getInstance();
const b = GameConfig.getInstance();
console.log(`same object: ${a === b}`);
console.log(`single cost: ${a.singleCost()}, ten cost: ${a.tenCost()}`);

console.log(`lazy holder same object: ${GameConfig.getInstance() === GameConfig.getInstance()}`);
