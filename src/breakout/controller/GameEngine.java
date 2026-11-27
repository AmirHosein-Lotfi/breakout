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

    private Paddle paddle;
    private Ball ball;
    private GameState state;
    private BreakoutCanvas canvas;
    private Timer timer;

    private boolean leftPressed;
    private boolean rightPressed;

    public GameEngine() {
        paddle = new Paddle();
        ball = new Ball();
        ball.placeOnPaddle(paddle);
        state = GameState.READY;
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

            if (ball.getY() > BreakoutCanvas.CANVAS_HEIGHT) {
                state = GameState.READY;
            }
        }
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

    public BreakoutCanvas getCanvas() {
        return canvas;
    }
}
