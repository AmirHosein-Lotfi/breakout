package breakout.model;

public class Brick {
    public static final int WIDTH = 85;
    public static final int HEIGHT = 25;
    private static final int POINTS = 100;

    private int x;
    private int y;
    private boolean destroyed;

    public Brick(int x, int y) {
        this.x = x;
        this.y = y;
        destroyed = false;
    }

    public void hit() {
        destroyed = true;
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
