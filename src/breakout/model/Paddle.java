package breakout.model;

public class Paddle {
    private static final int WIDTH = 100;
    private static final int HEIGHT = 15;
    private static final int Y = 545;
    private static final int SPEED = 8;
    private static final int MIN_X = 0;
    private static final int MAX_X = 700;

    private int x;

    public Paddle() {
        x = MAX_X / 2;
    }

    public void moveLeft() {
        x = x - SPEED;
        if (x < MIN_X) {
            x = MIN_X;
        }
    }

    public void moveRight() {
        x = x + SPEED;
        if (x > MAX_X) {
            x = MAX_X;
        }
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return Y;
    }

    public int getWidth() {
        return WIDTH;
    }

    public int getHeight() {
        return HEIGHT;
    }
}
