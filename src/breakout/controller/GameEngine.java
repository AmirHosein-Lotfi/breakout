package breakout.controller;

import breakout.GameConfig;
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
        timer = new Timer(GameConfig.TICK_MS, this);
    }

    private void resetGame() {
        paddle = new Paddle();
        ball = new Ball();
        ball.placeOnPaddle(paddle);
        createBricks();
        lives = GameConfig.START_LIVES;
        score = 0;
        state = GameState.READY;
    }

    private void createBricks() {
        bricks = new Brick[GameConfig.BRICK_ROWS][GameConfig.BRICK_COLS];
        for (int row = 0; row < GameConfig.BRICK_ROWS; row++) {
            for (int col = 0; col < GameConfig.BRICK_COLS; col++) {
                int x = GameConfig.BRICKS_START_X + col * (GameConfig.BRICK_WIDTH + GameConfig.BRICK_GAP);
                int y = GameConfig.BRICKS_START_Y + row * (GameConfig.BRICK_HEIGHT + GameConfig.BRICK_GAP);
                int hits = GameConfig.NORMAL_HITS;
                if (row < GameConfig.STRONG_ROWS) {
                    hits = GameConfig.STRONG_HITS;
                }
                bricks[row][col] = new Brick(x, y, hits);
            }
        }
        bricksLeft = GameConfig.BRICK_ROWS * GameConfig.BRICK_COLS;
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
        if (ball.getY() + diameter > GameConfig.CANVAS_HEIGHT) {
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

        double angle = offset * Math.toRadians(GameConfig.MAX_BOUNCE_ANGLE);
        double speed = Math.hypot(ball.getVx(), ball.getVy());

        ball.setVx(speed * Math.sin(angle));
        ball.setVy(-Math.abs(speed * Math.cos(angle)));

        ball.setY(paddle.getY() - diameter);
    }

    private void checkBrickCollisions() {
        int diameter = ball.getRadius() * 2;

        for (int row = 0; row < GameConfig.BRICK_ROWS; row++) {
            for (int col = 0; col < GameConfig.BRICK_COLS; col++) {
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
        if (ball.getX() + diameter > GameConfig.CANVAS_WIDTH) {
            ball.setX(GameConfig.CANVAS_WIDTH - diameter);
            ball.reverseX();
        }
        if (ball.getY() < GameConfig.HUD_HEIGHT) {
            ball.setY(GameConfig.HUD_HEIGHT);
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
