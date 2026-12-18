import zero.Color;
import zero.GameApp;

// The rock you click. Deeper layers have more HP and pay more
public class Rock {
    // Layer names, top to bottom
    public static final String[] LAYER_NAMES = {"Dirt", "Stone", "Iron", "Gold", "Diamond"};
    // HP per layer
    private static final int[] LAYER_HP = {5, 10, 20, 40, 80};
    // Pay per layer
    private static final int[] LAYER_PAY = {2, 5, 12, 30, 80};
    // Total earned needed to unlock each layer
    private static final int[] LAYER_UNLOCK = {0, 50, 200, 600, 1500};
    // Rock colour per layer
    private static final Color[] LAYER_COLORS = {
        Color.rgb(140, 95, 60), Color.rgb(130, 130, 140), Color.rgb(170, 150, 140),
        Color.rgb(230, 190, 60), Color.rgb(110, 220, 235)
    };

    // crack lines {x1, y1, x2, y2} from the rock's centre. more damage = more lines drawn
    private static final double[][] CRACKS = {
        {-10, -60, 5, -20}, {5, -20, -15, 10},
        {30, -40, 15, 0}, {15, 0, 40, 30},
        {-50, 10, -15, 10}, {-15, 10, -5, 55}
    };
    private static final int[] LINES_PER_STAGE = {0, 2, 4, 6};

    private final double x;
    private final double y;
    private final double size;
    private int layer;
    private double maxHp;
    private double hp;

    /** Rock centred at (x, y). */
    public Rock(double x, double y, double size) {
        this.x = x;
        this.y = y;
        this.size = size;
        respawn(0, 1);
    }

    /** New rock. Gets 15% tougher each day. */
    public void respawn(int newLayer, int day) {
        layer = newLayer;
        maxHp = Math.ceil(LAYER_HP[layer] * (1 + 0.15 * (day - 1)));
        hp = maxHp;
    }

    /** Takes HP off. */
    public void takeDamage(double amount) {
        hp -= amount;
    }

    /** True when HP hits 0. */
    public boolean isBroken() {
        return hp <= 0;
    }

    /** True if the click hits the rock. */
    public boolean contains(double px, double py) {
        return Math.hypot(px - x, py - y) <= size / 2;
    }

    /** Cash you get for breaking it. */
    public int getPay() {
        return LAYER_PAY[layer];
    }

    /** Layer number (0 = Dirt). */
    public int getLayer() {
        return layer;
    }

    /** Layer name. */
    public String getLayerName() {
        return LAYER_NAMES[layer];
    }

    /** HP left (rounded up). */
    public int getHp() {
        return (int) Math.ceil(hp);
    }

    /** Deepest layer you can reach with this much earned. */
    public static int unlockedLayer(int totalEarned) {
        int unlocked = 0;
        for (int i = 0; i < LAYER_UNLOCK.length; i++) {
            if (totalEarned >= LAYER_UNLOCK[i]) {
                unlocked = i;
            }
        }
        return unlocked;
    }

    /** Cash needed for the next layer, or -1 if you're at the bottom. */
    public static int nextUnlock(int layer) {
        if (layer + 1 >= LAYER_UNLOCK.length) {
            return -1;
        }
        return LAYER_UNLOCK[layer + 1];
    }

    /** Crack stage: 0 = fine, 3 = almost broken. */
    public int crackStage() {
        double damaged = 1 - hp / maxHp;
        if (damaged >= 0.75) return 3;
        if (damaged >= 0.45) return 2;
        if (damaged >= 0.15) return 1;
        return 0;
    }

    /** Draws the rock, cracks and HP bar. */
    public void draw(GameApp app) {
        app.fill(Color.rgb(40, 30, 25));
        app.circle(x + 6, y + 8, size);
        app.fill(LAYER_COLORS[layer]);
        app.circle(x, y, size);

        // more damage = more crack lines
        app.stroke(Color.rgb(30, 20, 15));
        app.strokeWidth(4);
        int lines = LINES_PER_STAGE[crackStage()];
        for (int i = 0; i < lines; i++) {
            app.line(x + CRACKS[i][0], y + CRACKS[i][1], x + CRACKS[i][2], y + CRACKS[i][3]);
        }

        double barWidth = 140;
        app.fill(Color.rgb(60, 20, 20));
        app.rect(x - barWidth / 2, y + size / 2 + 14, barWidth, 10);
        app.fill(Color.rgb(90, 220, 90));
        app.rect(x - barWidth / 2, y + size / 2 + 14, barWidth * Math.max(0, hp / maxHp), 10);
    }
}
