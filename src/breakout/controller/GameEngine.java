package breakout.controller;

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
    private BreakoutCanvas canvas;
    private Timer timer;

    private boolean leftPressed;
    private boolean rightPressed;

    public GameEngine() {
        paddle = new Paddle();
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
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            leftPressed = true;
        }
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            rightPressed = true;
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

    public BreakoutCanvas getCanvas() {
        return canvas;
    }
}
