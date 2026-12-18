// Player's money and upgrades
public class Player {
    private int cash = 0;
    private int totalEarned = 0;
    private int pickaxeLevel = 0;
    private int miners = 0;
    private int drills = 0;

    /** Fresh start for a new game. */
    public void reset() {
        cash = 0;
        totalEarned = 0;
        pickaxeLevel = 0;
        miners = 0;
        drills = 0;
    }

    /** Adds cash. */
    public void earn(int amount) {
        cash += amount;
        totalEarned += amount;
    }

    /** Spends cash if you have enough. Returns false if you don't. */
    public boolean spend(int amount) {
        if (amount > cash) {
            return false;
        }
        cash -= amount;
        return true;
    }

    /** Damage per click. */
    public int clickDamage() {
        return 1 + pickaxeLevel;
    }

    /** Auto damage per second from miners and drills. */
    public double damagePerSecond() {
        return miners * 1.0 + drills * 5.0;
    }

    /** Pickaxe +1 level. */
    public void addPickaxeLevel() { pickaxeLevel++; }

    /** Adds a miner. */
    public void addMiner() { miners++; }

    /** Adds a drill. */
    public void addDrill() { drills++; }

    /** Cash right now. */
    public int getCash() { return cash; }

    /** Everything earned this game, even if spent. */
    public int getTotalEarned() { return totalEarned; }

    /** Pickaxe level (starts at 0). */
    public int getPickaxeLevel() { return pickaxeLevel; }

    /** Miners owned. */
    public int getMiners() { return miners; }

    /** Drills owned. */
    public int getDrills() { return drills; }
}
