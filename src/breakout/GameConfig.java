package breakout;

public class GameConfig {
    public static final int CANVAS_WIDTH = 800;
    public static final int CANVAS_HEIGHT = 600;
    public static final int HUD_HEIGHT = 35;
    public static final int TICK_MS = 1000 / 60;
    public static final int START_LIVES = 3;

    public static final int PADDLE_WIDTH = 100;
    public static final int PADDLE_HEIGHT = 15;
    public static final int PADDLE_Y = 545;
    public static final int PADDLE_SPEED = 8;
    public static final int PADDLE_MIN_X = 0;
    public static final int PADDLE_MAX_X = CANVAS_WIDTH - PADDLE_WIDTH;

    public static final int BALL_RADIUS = 8;
    public static final double BALL_SPEED = 6.0;
    public static final double BALL_LAUNCH_ANGLE = 30;
    public static final double MAX_BOUNCE_ANGLE = 60;

    public static final int BRICK_ROWS = 5;
    public static final int BRICK_COLS = 8;
    public static final int BRICK_WIDTH = 85;
    public static final int BRICK_HEIGHT = 25;
    public static final int BRICK_GAP = 6;
    public static final int BRICKS_START_X = 39;
    public static final int BRICKS_START_Y = 60;
    public static final int BRICK_POINTS = 100;
    public static final int STRONG_ROWS = 2;
    public static final int STRONG_HITS = 2;
    public static final int NORMAL_HITS = 1;

    public static final int HUD_MARGIN = 15;
    public static final int HUD_TEXT_Y = 23;
    public static final int HUD_FONT_SIZE = 16;
    public static final int MESSAGE_FONT_SIZE = 32;
}
