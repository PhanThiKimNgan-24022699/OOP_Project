package group6.oop.bomberman.util;

import java.util.prefs.Preferences;
import java.util.prefs.BackingStoreException;

public class HighScoreManager {

    private static final Preferences preferences =
            Preferences.userNodeForPackage(HighScoreManager.class);

    private static final String HIGH_SCORE_KEY = "highScore";

    // Lấy High Score đã lưu
    public static int getHighScore() {
        return preferences.getInt(HIGH_SCORE_KEY, 0);

    }

    // Cập nhật High Score nếu điểm hiện tại cao hơn
    public static void updateHighScore(int currentScore) {

        int highScore = getHighScore();

        if (currentScore > highScore) {

            preferences.putInt(HIGH_SCORE_KEY, currentScore);

            try {
                preferences.flush();
            } catch (BackingStoreException e) {
                System.err.println("Không thể lưu High Score: "
                        + e.getMessage());
            }
        }
    }

    // Đặt lại High Score
    public static void resetHighScore() {

        preferences.putInt(HIGH_SCORE_KEY, 0);

        try {
            preferences.flush();
        } catch (BackingStoreException e) {
            System.err.println("Không thể đặt lại High Score: "
                    + e.getMessage());
        }
    }
}
