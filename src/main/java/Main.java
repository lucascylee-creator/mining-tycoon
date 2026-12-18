import zero.Color;
import zero.GameApp;
import zero.Key;

// Mining Tycoon: break rocks and dig deeper
public class Main extends GameApp {
    private static final double ROCK_X = 400;
    private static final double ROCK_Y = 200;

    private final Player player = new Player();
    private final Rock rock = new Rock(ROCK_X, ROCK_Y, 170);

    private String message = "";
    private double messageTime = 0;

    @Override
    public void settings() {
        title("Mining Tycoon");
    }

    @Override
    public void update(double seconds) {
        messageTime -= seconds;
        if (mousePressed() && rock.contains(mouseX(), mouseY())) {
            mine();
        }
        if (keyPressed(Key.SPACE)) {
            mine();
        }
    }

    // One hit on the rock
    private void mine() {
        rock.takeDamage(player.clickDamage());
        if (rock.isBroken()) {
            breakRock();
        }
    }

    // Pay out, then make the next rock
    private void breakRock() {
        player.earn(rock.getPay());
        int oldLayer = rock.getLayer();
        rock.respawn(Rock.unlockedLayer(player.getTotalEarned()), 1);
        if (rock.getLayer() > oldLayer) {
            showMessage("New layer unlocked: " + rock.getLayerName() + "!");
        }
    }

    private void showMessage(String text) {
        message = text;
        messageTime = 2;
    }

    @Override
    public void draw() {
        background(Color.rgb(50, 38, 30));
        rock.draw(this);

        fill(Color.rgb(25, 18, 14));
        rect(0, 0, width(), 44);
        fill(Color.GOLD);
        textSize(22);
        text("$" + player.getCash(), 16, 30);

        fill(Color.WHITE);
        textSize(16);
        textCentered(rock.getLayerName() + " layer  |  pays $" + rock.getPay(), ROCK_X, 340);
        int next = Rock.nextUnlock(rock.getLayer());
        if (next > 0) {
            textSize(13);
            textCentered("Next layer at $" + next + " earned", ROCK_X, 360);
        }
        if (messageTime > 0) {
            fill(Color.GOLD);
            textSize(20);
            textCentered(message, width() / 2, 80);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
