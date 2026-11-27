package breakout;

import breakout.controller.GameEngine;

import javax.swing.JFrame;

public class Main {
    public static void main(String[] args) {
        GameEngine engine = new GameEngine();

        JFrame frame = new JFrame("Breakout");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.add(engine.getCanvas());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        engine.start();
    }
}
