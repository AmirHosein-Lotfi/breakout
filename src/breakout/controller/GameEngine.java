package breakout.controller;

import breakout.model.Ball;
import breakout.model.Brick;
import breakout.model.GameState;
import breakout.model.Paddle;
import breakout.storage.FileScoreStorage;
import breakout.storage.HighScoreStorage;
import breakout.storage.InMemoryScoreStorage;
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

    private static final int BRICK_ROWS = 5;
    private static final int BRICK_COLS = 8;
    private static final int BRICK_GAP = 6;
    private static final int BRICKS_START_X = 39;
    private static final int BRICKS_START_Y = 60;
    private static final int STRONG_ROWS = 2;
    private static final int STRONG_HITS = 2;
    private static final int NORMAL_HITS = 1;

    private Paddle paddle;
    private Ball ball;
    private Brick[][] bricks;
    private int bricksLeft;
    private GameState state;
    private int lives;
    private int score;
    private int highScore;
    private HighScoreStorage storage;
    private HighScoreStorage memoryStorage;
    private HighScoreStorage fileStorage;
    private boolean usingFile;
    private BreakoutCanvas canvas;
    private Timer timer;

    private boolean leftPressed;
    private boolean rightPressed;

    public GameEngine() {
        memoryStorage = new InMemoryScoreStorage();
        fileStorage = new FileScoreStorage();
        storage = memoryStorage;
        usingFile = false;
        highScore = storage.loadHighScore();
        resetGame();
        canvas = new BreakoutCanvas(this);
        canvas.addKeyListener(this);
        timer = new Timer(TICK_MS, this);
    }

    private void resetGame() {
        paddle = new Paddle();
        ball = new Ball();
        ball.placeOnPaddle(paddle);
        createBricks();
        lives = START_LIVES;
        score = 0;
        state = GameState.READY;
    }

    private void createBricks() {
        bricks = new Brick[BRICK_ROWS][BRICK_COLS];
        for (int row = 0; row < BRICK_ROWS; row++) {
            for (int col = 0; col < BRICK_COLS; col++) {
                int x = BRICKS_START_X + col * (Brick.WIDTH + BRICK_GAP);
                int y = BRICKS_START_Y + row * (Brick.HEIGHT + BRICK_GAP);
                int hits = NORMAL_HITS;
                if (row < STRONG_ROWS) {
                    hits = STRONG_HITS;
                }
                bricks[row][col] = new Brick(x, y, hits);
            }
        }
        bricksLeft = BRICK_ROWS * BRICK_COLS;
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
        if (state != GameState.READY && state != GameState.RUNNING) {
            return;
        }

        if (leftPressed) {
            paddle.moveLeft();
        }
        if (rightPressed) {
            paddle.moveRight();
        }

        if (state == GameState.READY) {
            ball.placeOnPaddle(paddle);
            return;
        }

        ball.move();
        checkWallCollisions();
        checkPaddleCollision();
        checkBrickCollisions();

        if (bricksLeft == 0) {
            state = GameState.VICTORY;
            saveHighScore();
            return;
        }

        int diameter = ball.getRadius() * 2;
        if (ball.getY() + diameter > BreakoutCanvas.CANVAS_HEIGHT) {
            lives--;
            if (lives > 0) {
                state = GameState.READY;
            } else {
                state = GameState.GAME_OVER;
                saveHighScore();
            }
        }
    }

    private void saveHighScore() {
        if (score > highScore) {
            highScore = score;
            storage.saveHighScore(highScore);
        }
    }

    private void switchStorage() {
        if (usingFile) {
            storage = memoryStorage;
            usingFile = false;
        } else {
            storage = fileStorage;
            usingFile = true;
        }
        highScore = storage.loadHighScore();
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
        if (offset > 1) {
            offset = 1;
        }
        if (offset < -1) {
            offset = -1;
        }

        double angle = offset * Math.toRadians(MAX_BOUNCE_ANGLE);
        double speed = Math.hypot(ball.getVx(), ball.getVy());

        ball.setVx(speed * Math.sin(angle));
        ball.setVy(-Math.abs(speed * Math.cos(angle)));

        ball.setY(paddle.getY() - diameter);
    }

    private void checkBrickCollisions() {
        int diameter = ball.getRadius() * 2;

        for (int row = 0; row < BRICK_ROWS; row++) {
            for (int col = 0; col < BRICK_COLS; col++) {
                Brick brick = bricks[row][col];
                if (brick.isDestroyed()) {
                    continue;
                }

                double overlapLeft = ball.getX() + diameter - brick.getX();
                double overlapRight = brick.getX() + brick.getWidth() - ball.getX();
                double overlapTop = ball.getY() + diameter - brick.getY();
                double overlapBottom = brick.getY() + brick.getHeight() - ball.getY();

                if (overlapLeft <= 0 || overlapRight <= 0 || overlapTop <= 0 || overlapBottom <= 0) {
                    continue;
                }

                brick.hit();
                if (brick.isDestroyed()) {
                    bricksLeft--;
                    score += brick.getPoints();
                }

                double overlapX = Math.min(overlapLeft, overlapRight);
                double overlapY = Math.min(overlapTop, overlapBottom);
                if (overlapX < overlapY) {
                    ball.reverseX();
                } else {
                    ball.reverseY();
                }

                return;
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
        if (ball.getY() < BreakoutCanvas.HUD_HEIGHT) {
            ball.setY(BreakoutCanvas.HUD_HEIGHT);
            ball.reverseY();
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_LEFT) {
            leftPressed = true;
        }
        if (key == KeyEvent.VK_RIGHT) {
            rightPressed = true;
        }
        if (key == KeyEvent.VK_SPACE && state == GameState.READY) {
            ball.launch();
            state = GameState.RUNNING;
        }
        if (key == KeyEvent.VK_P) {
            if (state == GameState.RUNNING) {
                state = GameState.PAUSED;
            } else if (state == GameState.PAUSED) {
                state = GameState.RUNNING;
            }
        }
        if (key == KeyEvent.VK_R) {
            saveHighScore();
            resetGame();
        }
        if (key == KeyEvent.VK_S) {
            switchStorage();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_LEFT) {
            leftPressed = false;
        }
        if (key == KeyEvent.VK_RIGHT) {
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

    public Brick[][] getBricks() {
        return bricks;
    }

    public GameState getState() {
        return state;
    }

    public int getLives() {
        return lives;
    }

    public int getScore() {
        return score;
    }

    public int getHighScore() {
        return highScore;
    }

    public boolean isUsingFile() {
        return usingFile;
    }

    public BreakoutCanvas getCanvas() {
        return canvas;
    }
}
