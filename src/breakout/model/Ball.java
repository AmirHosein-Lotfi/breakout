package breakout.model;

import breakout.GameConfig;

public class Ball {
    private double x;
    private double y;
    private double vx;
    private double vy;

    public void move() {
        x += vx;
        y += vy;
    }

    public void reverseX() {
        vx = -vx;
    }

    public void reverseY() {
        vy = -vy;
    }

    public void placeOnPaddle(Paddle paddle) {
        x = paddle.getX() + paddle.getWidth() / 2.0 - GameConfig.BALL_RADIUS;
        y = paddle.getY() - 2 * GameConfig.BALL_RADIUS;
        vx = 0;
        vy = 0;
    }

    public void launch() {
        double angle = Math.toRadians(GameConfig.BALL_LAUNCH_ANGLE);
        vx = GameConfig.BALL_SPEED * Math.sin(angle);
        vy = -GameConfig.BALL_SPEED * Math.cos(angle);
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getVx() {
        return vx;
    }

    public void setVx(double vx) {
        this.vx = vx;
    }

    public double getVy() {
        return vy;
    }

    public void setVy(double vy) {
        this.vy = vy;
    }

    public int getRadius() {
        return GameConfig.BALL_RADIUS;
    }
}
