# Breakout

A simple Breakout game in Java. It is my project for the Advanced Programming course.

You move a paddle and hit a ball. The ball breaks the bricks. Break all 40 bricks to win.

## How to run

You need Java 21. The game uses plain Java Swing, not the ACM library.

```
javac -d out -sourcepath src src/breakout/Main.java
java -cp out breakout.Main
```

## Keys

| Key | What it does |
|---|---|
| Left / Right | Move the paddle |
| Space | Start the ball |
| P | Pause |
| R | Restart |
| S | Save high score in memory or in a file |

## Rules

- You have 3 lives.
- Each brick gives 100 points.
- The top 2 rows need 2 hits.
- The high score stays when you restart.

## Files

- `GameConfig`: all the game numbers
- `model`: Paddle, Ball, Brick, GameState
- `view`: BreakoutCanvas (draws the game)
- `controller`: GameEngine (game loop and keys)
- `storage`: saves the high score
