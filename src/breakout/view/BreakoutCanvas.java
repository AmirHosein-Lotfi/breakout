package breakout.view;

import breakout.GameConfig;
import breakout.controller.GameEngine;
import breakout.model.Ball;
import breakout.model.Brick;
import breakout.model.GameState;
import breakout.model.Paddle;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import javax.swing.JPanel;

public class BreakoutCanvas extends JPanel {
    private static final Color BACKGROUND_COLOR = new Color(20, 24, 40);
    private static final Color HUD_COLOR = new Color(40, 46, 70);
    private static final Color PADDLE_COLOR = new Color(120, 220, 160);
    private static final Color BALL_COLOR = new Color(250, 200, 70);
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color[] BRICK_COLORS = {
            new Color(230, 80, 80),
            new Color(240, 150, 60),
            new Color(240, 210, 70),
            new Color(90, 190, 110),
            new Color(80, 150, 230)
    };

    private static final Font HUD_FONT = new Font("SansSerif", Font.BOLD, GameConfig.HUD_FONT_SIZE);
    private static final Font MESSAGE_FONT = new Font("SansSerif", Font.BOLD, GameConfig.MESSAGE_FONT_SIZE);

    private GameEngine engine;

    public BreakoutCanvas(GameEngine engine) {
        this.engine = engine;
        setPreferredSize(new Dimension(GameConfig.CANVAS_WIDTH, GameConfig.CANVAS_HEIGHT));
        setBackground(BACKGROUND_COLOR);
        setFocusable(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        drawBricks(g);

        Paddle paddle = engine.getPaddle();
        g.setColor(PADDLE_COLOR);
        g.fillRect(paddle.getX(), paddle.getY(), paddle.getWidth(), paddle.getHeight());

        Ball ball = engine.getBall();
        int diameter = ball.getRadius() * 2;
        g.setColor(BALL_COLOR);
        g.fillOval((int) ball.getX(), (int) ball.getY(), diameter, diameter);

        drawHud(g);

        GameState state = engine.getState();
        if (state == GameState.PAUSED) {
            drawMessage(g, "PAUSED - press P");
        } else if (state == GameState.GAME_OVER) {
            drawMessage(g, "GAME OVER - press R");
        } else if (state == GameState.VICTORY) {
            drawMessage(g, "YOU WIN! Score: " + engine.getScore() + " - press R");
        }
    }

    private void drawBricks(Graphics g) {
        Brick[][] bricks = engine.getBricks();
        for (int row = 0; row < bricks.length; row++) {
            for (int col = 0; col < bricks[row].length; col++) {
                Brick brick = bricks[row][col];
                if (brick.isDestroyed()) {
                    continue;
                }
                if (brick.isDamaged()) {
                    g.setColor(BRICK_COLORS[row].darker());
                } else {
                    g.setColor(BRICK_COLORS[row]);
                }
                g.fillRect(brick.getX(), brick.getY(), brick.getWidth(), brick.getHeight());
            }
        }
    }

    private void drawHud(Graphics g) {
        g.setColor(HUD_COLOR);
        g.fillRect(0, 0, GameConfig.CANVAS_WIDTH, GameConfig.HUD_HEIGHT);

        g.setFont(HUD_FONT);
        g.setColor(TEXT_COLOR);

        String scoreText = "Score: " + engine.getScore();
        String livesText = "Lives: " + engine.getLives();
        String storageName = "Memory";
        if (engine.isUsingFile()) {
            storageName = "File";
        }
        String highText = "High (" + storageName + "): " + engine.getHighScore();

        int livesWidth = g.getFontMetrics().stringWidth(livesText);
        int highWidth = g.getFontMetrics().stringWidth(highText);

        g.drawString(scoreText, GameConfig.HUD_MARGIN, GameConfig.HUD_TEXT_Y);
        g.drawString(livesText, (GameConfig.CANVAS_WIDTH - livesWidth) / 2, GameConfig.HUD_TEXT_Y);
        g.drawString(highText, GameConfig.CANVAS_WIDTH - GameConfig.HUD_MARGIN - highWidth, GameConfig.HUD_TEXT_Y);
    }

    private void drawMessage(Graphics g, String text) {
        g.setFont(MESSAGE_FONT);
        g.setColor(TEXT_COLOR);
        int textWidth = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (GameConfig.CANVAS_WIDTH - textWidth) / 2, GameConfig.CANVAS_HEIGHT / 2);
    }
}
