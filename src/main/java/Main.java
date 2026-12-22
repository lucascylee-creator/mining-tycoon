import zero.Color;
import zero.GameApp;
import zero.Key;

// Mining Tycoon: you get 3 days to dig up as much cash as you can
public class Main extends GameApp {
    // screens
    private static final int TITLE = 0;
    private static final int PLAYING = 1;
    private static final int DAY_OVER = 2;
    private static final int GAME_OVER = 3;

    private static final int TOTAL_DAYS = 3;
    private static final double DAY_LENGTH = 60;

    private static final double ROCK_X = 400;
    private static final double ROCK_Y = 200;


    private final Player player = new Player();
    private final Rock rock = new Rock(ROCK_X, ROCK_Y, 170);

    private int state = TITLE;
    private int day = 1;
    private double timeLeft = DAY_LENGTH;
    private int earnedAtDayStart = 0;
    private int lastDayEarnings = 0;
    private int bestDay = 0;
    private int bestEver = 0;

    private String message = "";
    private double messageTime = 0;

    @Override
    public void settings() {
        title("Mining Tycoon");
    }

    @Override
    public void update(double seconds) {
        boolean clicked = mousePressed();
        if (state == TITLE) {
            if (clicked || keyPressed(Key.SPACE)) startGame();
        } else if (state == PLAYING) {
            updatePlaying(seconds, clicked);
        } else if (state == DAY_OVER) {
            if (clicked || keyPressed(Key.SPACE)) {
                day++;
                startDay();
            }
        } else if (state == GAME_OVER) {
            if (clicked || keyPressed(Key.SPACE)) state = TITLE;
        }
    }

    // New 3-day game
    private void startGame() {
        player.reset();
        day = 1;
        bestDay = 0;
        startDay();
    }

    // Next day. Cash and upgrades carry over
    private void startDay() {
        timeLeft = DAY_LENGTH;
        earnedAtDayStart = player.getTotalEarned();
        rock.respawn(Rock.unlockedLayer(player.getTotalEarned()), day);
        showMessage("Day " + day + ": dig until the dinner bell!");
        state = PLAYING;
    }

    private void updatePlaying(double seconds, boolean clicked) {
        timeLeft -= seconds;
        messageTime -= seconds;

        if (clicked) {
            handleClick(mouseX(), mouseY());
        }
        if (keyPressed(Key.SPACE)) {
            mine();
        }

        if (timeLeft <= 0) {
            endDay();
        }
    }

    // Mine if the click hit the rock
    private void handleClick(double x, double y) {
        if (rock.contains(x, y)) {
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
        rock.respawn(Rock.unlockedLayer(player.getTotalEarned()), day);
        if (rock.getLayer() > oldLayer) {
            showMessage("New layer unlocked: " + rock.getLayerName() + "!");
        }
    }

    // Dinner bell: end the day, or the game after day 3
    private void endDay() {
        lastDayEarnings = player.getTotalEarned() - earnedAtDayStart;
        bestDay = Math.max(bestDay, lastDayEarnings);
        if (day < TOTAL_DAYS) {
            state = DAY_OVER;
        } else {
            bestEver = Math.max(bestEver, player.getTotalEarned());
            state = GAME_OVER;
        }
    }

    private void showMessage(String text) {
        message = text;
        messageTime = 2;
    }

    @Override
    public void draw() {
        if (state == TITLE) {
            drawTitle();
        } else if (state == PLAYING) {
            drawPlaying();
        } else if (state == DAY_OVER) {
            drawDayOver();
        } else {
            drawGameOver();
        }
    }

    private void drawTitle() {
        background(Color.rgb(35, 25, 20));
        fill(Color.GOLD);
        textSize(48);
        textCentered("MINING TYCOON", width() / 2, 120);
        fill(Color.WHITE);
        textSize(18);
        textCentered("Dig until the dinner bell rings.", width() / 2, 160);
        textSize(16);
        textCentered("Click the rock (or press SPACE) to mine it for cash.", width() / 2, 230);
        textCentered("Break rocks to unlock deeper, richer layers.", width() / 2, 258);
        textCentered("You have 3 days of 60 seconds. Earn as much as you can!", width() / 2, 286);
        fill(Color.GOLD);
        textSize(22);
        textCentered("Click to start", width() / 2, 390);
        if (bestEver > 0) {
            fill(Color.WHITE);
            textSize(16);
            textCentered("Best ever: $" + bestEver, width() / 2, 430);
        }
    }

    private void drawPlaying() {
        background(Color.rgb(50, 38, 30));
        rock.draw(this);
        drawHud();
    }

    private void drawHud() {
        fill(Color.rgb(25, 18, 14));
        rect(0, 0, width(), 44);
        fill(Color.GOLD);
        textSize(22);
        text("$" + player.getCash(), 16, 30);
        fill(Color.WHITE);
        textCentered("Day " + day + "/" + TOTAL_DAYS, width() / 2, 30);
        fill(timeLeft < 10 ? Color.rgb(255, 90, 90) : Color.WHITE);
        text("Dinner in " + (int) Math.ceil(timeLeft) + "s", width() - 190, 30);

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

    private void drawDayOver() {
        background(Color.rgb(30, 22, 40));
        fill(Color.GOLD);
        textSize(40);
        textCentered("DING! Dinner time!", width() / 2, 150);
        fill(Color.WHITE);
        textSize(22);
        textCentered("Day " + day + " done. You earned $" + lastDayEarnings, width() / 2, 220);
        textSize(18);
        textCentered("Cash: $" + player.getCash() + "   Layer: " + rock.getLayerName(), width() / 2, 260);
        fill(Color.GOLD);
        textSize(22);
        textCentered("Click to start Day " + (day + 1), width() / 2, 360);
    }

    private void drawGameOver() {
        background(Color.rgb(20, 30, 25));
        fill(Color.GOLD);
        textSize(44);
        textCentered("3 DAYS DONE!", width() / 2, 130);
        fill(Color.WHITE);
        textSize(22);
        textCentered("Total earned: $" + player.getTotalEarned(), width() / 2, 200);
        textCentered("Best day: $" + bestDay, width() / 2, 240);
        textCentered("Deepest layer: " + rock.getLayerName(), width() / 2, 280);
        fill(Color.GOLD);
        textCentered("Best ever: $" + bestEver, width() / 2, 330);
        fill(Color.WHITE);
        textSize(18);
        textCentered("Click to go back to the title screen", width() / 2, 410);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
