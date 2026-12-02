package breakout.model;

import breakout.GameConfig;

public class Paddle {
    private int x;

    public Paddle() {
        x = GameConfig.PADDLE_MAX_X / 2;
    }

    public void moveLeft() {
        x -= GameConfig.PADDLE_SPEED;
        if (x < GameConfig.PADDLE_MIN_X) {
            x = GameConfig.PADDLE_MIN_X;
        }
    }

    public void moveRight() {
        x += GameConfig.PADDLE_SPEED;
        if (x > GameConfig.PADDLE_MAX_X) {
            x = GameConfig.PADDLE_MAX_X;
        }
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return GameConfig.PADDLE_Y;
    }

    public int getWidth() {
        return GameConfig.PADDLE_WIDTH;
    }

    public int getHeight() {
        return GameConfig.PADDLE_HEIGHT;
    }
}
