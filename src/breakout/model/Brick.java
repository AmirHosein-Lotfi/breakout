package breakout.model;

import breakout.GameConfig;

public class Brick {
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
        hitsLeft--;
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
        return GameConfig.BRICK_WIDTH;
    }

    public int getHeight() {
        return GameConfig.BRICK_HEIGHT;
    }

    public int getPoints() {
        return GameConfig.BRICK_POINTS;
    }
}
