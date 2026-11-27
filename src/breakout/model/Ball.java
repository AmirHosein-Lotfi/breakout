package breakout.model;

public class Ball {
    private static final int RADIUS = 8;
    private static final double SPEED = 6.0;
    private static final double LAUNCH_ANGLE = 30;

    private double x;
    private double y;
    private double vx;
    private double vy;

    public void move() {
        x = x + vx;
        y = y + vy;
    }

    public void reverseX() {
        vx = -vx;
    }

    public void reverseY() {
        vy = -vy;
    }

    public void placeOnPaddle(Paddle paddle) {
        x = paddle.getX() + paddle.getWidth() / 2.0 - RADIUS;
        y = paddle.getY() - 2 * RADIUS;
        vx = 0;
        vy = 0;
    }

    public void launch() {
        double angle = Math.toRadians(LAUNCH_ANGLE);
        vx = SPEED * Math.sin(angle);
        vy = -SPEED * Math.cos(angle);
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
        return RADIUS;
    }
}
