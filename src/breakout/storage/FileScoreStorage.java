package breakout.storage;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

public class FileScoreStorage implements HighScoreStorage {
    private static final String FILE_NAME = "highscore.txt";

    @Override
    public int loadHighScore() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return 0;
        }

        try (Scanner scanner = new Scanner(file)) {
            if (scanner.hasNextInt()) {
                return scanner.nextInt();
            }
        } catch (FileNotFoundException e) {
            System.out.println("couldn't read " + FILE_NAME);
        }
        return 0;
    }

    @Override
    public void saveHighScore(int score) {
        try (PrintWriter writer = new PrintWriter(FILE_NAME)) {
            writer.println(score);
        } catch (FileNotFoundException e) {
            System.out.println("couldn't save " + FILE_NAME);
        }
    }
}
