package breakout.controller;

import breakout.model.Ball;
import breakout.model.GameState;
import breakout.model.Paddle;
import breakout.view.BreakoutCanvas;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.Timer;

public class GameEngine implements ActionListener, KeyListener {
    private static final int TICK_MS = 1000 / 60;
    private static final int START_LIVES = 3;
    private static final double MAX_BOUNCE_ANGLE = 60;

    private Paddle paddle;
    private Ball ball;
    private GameState state;
    private int lives;
    private BreakoutCanvas canvas;
    private Timer timer;

    private boolean leftPressed;
    private boolean rightPressed;

    public GameEngine() {
        paddle = new Paddle();
        ball = new Ball();
        ball.placeOnPaddle(paddle);
        state = GameState.READY;
        lives = START_LIVES;
        canvas = new BreakoutCanvas(this);
        canvas.addKeyListener(this);
        timer = new Timer(TICK_MS, this);
    }

    public void start() {
        timer.start();
        canvas.requestFocusInWindow();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        update();
        canvas.repaint();
    }

    private void update() {
        if (leftPressed) {
            paddle.moveLeft();
        }
        if (rightPressed) {
            paddle.moveRight();
        }

        if (state == GameState.READY) {
            ball.placeOnPaddle(paddle);
        } else if (state == GameState.RUNNING) {
            ball.move();
            checkWallCollisions();
            checkPaddleCollision();

            if (ball.getY() > BreakoutCanvas.CANVAS_HEIGHT) {
                lives = lives - 1;
                if (lives > 0) {
                    state = GameState.READY;
                } else {
                    state = GameState.GAME_OVER;
                }
            }
        }
    }

    private void checkPaddleCollision() {
        int diameter = ball.getRadius() * 2;

        boolean touching = ball.getX() + diameter > paddle.getX()
                && ball.getX() < paddle.getX() + paddle.getWidth()
                && ball.getY() + diameter > paddle.getY()
                && ball.getY() < paddle.getY() + paddle.getHeight();

        if (!touching || ball.getVy() < 0) {
            return;
        }

        double paddleCenter = paddle.getX() + paddle.getWidth() / 2.0;
        double ballCenter = ball.getX() + ball.getRadius();
        double deltaX = ballCenter - paddleCenter;
        double halfWidth = paddle.getWidth() / 2.0;

        double offset = deltaX / halfWidth;
        offset = Math.max(-1.0, Math.min(1.0, offset));

        double angle = offset * Math.toRadians(MAX_BOUNCE_ANGLE);
        double speed = Math.hypot(ball.getVx(), ball.getVy());

        ball.setVx(speed * Math.sin(angle));
        ball.setVy(-Math.abs(speed * Math.cos(angle)));

        ball.setY(paddle.getY() - diameter);
    }

    private void checkWallCollisions() {
        int diameter = ball.getRadius() * 2;

        if (ball.getX() < 0) {
            ball.setX(0);
            ball.reverseX();
        }
        if (ball.getX() + diameter > BreakoutCanvas.CANVAS_WIDTH) {
            ball.setX(BreakoutCanvas.CANVAS_WIDTH - diameter);
            ball.reverseX();
        }
        if (ball.getY() < 0) {
            ball.setY(0);
            ball.reverseY();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            leftPressed = true;
        }
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            rightPressed = true;
        }
        if (e.getKeyCode() == KeyEvent.VK_SPACE && state == GameState.READY) {
            ball.launch();
            state = GameState.RUNNING;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            leftPressed = false;
        }
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            rightPressed = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    public Paddle getPaddle() {
        return paddle;
    }

    public Ball getBall() {
        return ball;
    }

    public int getLives() {
        return lives;
    }

    public BreakoutCanvas getCanvas() {
        return canvas;
    }
}
