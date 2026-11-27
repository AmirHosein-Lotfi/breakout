package breakout.view;

import breakout.controller.GameEngine;
import breakout.model.Ball;
import breakout.model.Brick;
import breakout.model.Paddle;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JPanel;

public class BreakoutCanvas extends JPanel {
    public static final int CANVAS_WIDTH = 800;
    public static final int CANVAS_HEIGHT = 600;

    private static final Color BACKGROUND_COLOR = new Color(20, 24, 40);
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

    private GameEngine engine;

    public BreakoutCanvas(GameEngine engine) {
        this.engine = engine;
        setPreferredSize(new Dimension(CANVAS_WIDTH, CANVAS_HEIGHT));
        setBackground(BACKGROUND_COLOR);
        setFocusable(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Brick[][] bricks = engine.getBricks();
        for (int row = 0; row < bricks.length; row++) {
            g.setColor(BRICK_COLORS[row]);
            for (int col = 0; col < bricks[row].length; col++) {
                Brick brick = bricks[row][col];
                if (!brick.isDestroyed()) {
                    g.fillRect(brick.getX(), brick.getY(), brick.getWidth(), brick.getHeight());
                }
            }
        }

        Paddle paddle = engine.getPaddle();
        g.setColor(PADDLE_COLOR);
        g.fillRect(paddle.getX(), paddle.getY(), paddle.getWidth(), paddle.getHeight());

        Ball ball = engine.getBall();
        int diameter = ball.getRadius() * 2;
        g.setColor(BALL_COLOR);
        g.fillOval((int) ball.getX(), (int) ball.getY(), diameter, diameter);

        g.setColor(TEXT_COLOR);
        g.drawString("Lives: " + engine.getLives() + "   Score: " + engine.getScore()
                + "   High: " + engine.getHighScore(), 10, 20);
    }
}
