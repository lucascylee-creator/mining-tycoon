import zero.Color;
import zero.GameApp;

// Mining Tycoon: click the rock to get cash
public class Main extends GameApp {
    private static final double ROCK_X = 400;
    private static final double ROCK_Y = 200;
    private static final double ROCK_SIZE = 170;

    private int cash = 0;

    @Override
    public void settings() {
        title("Mining Tycoon");
    }

    @Override
    public void update(double seconds) {
        // only counts if you click inside the rock
        if (mousePressed() && Math.hypot(mouseX() - ROCK_X, mouseY() - ROCK_Y) <= ROCK_SIZE / 2) {
            cash++;
        }
    }

    @Override
    public void draw() {
        background(Color.rgb(50, 38, 30));
        fill(Color.rgb(130, 130, 140));
        circle(ROCK_X, ROCK_Y, ROCK_SIZE);

        fill(Color.GOLD);
        textSize(22);
        text("$" + cash, 16, 30);
        fill(Color.WHITE);
        textSize(16);
        textCentered("Click the rock to mine it", ROCK_X, 340);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
