package breakout.model;

public class Brick {
    public static final int WIDTH = 85;
    public static final int HEIGHT = 25;
    private static final int POINTS = 100;

    private int x;
    private int y;
    private int hitsLeft;
    private boolean damaged;
    private boolean destroyed;

    public Brick(int x, int y, int hits) {
        this.x = x;
        this.y = y;
        hitsLeft = hits;
        damaged = false;
        destroyed = false;
    }

    public void hit() {
        hitsLeft = hitsLeft - 1;
        if (hitsLeft <= 0) {
            destroyed = true;
        } else {
            damaged = true;
        }
    }

    public boolean isDamaged() {
        return damaged;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return WIDTH;
    }

    public int getHeight() {
        return HEIGHT;
    }

    public int getPoints() {
        return POINTS;
    }
}
