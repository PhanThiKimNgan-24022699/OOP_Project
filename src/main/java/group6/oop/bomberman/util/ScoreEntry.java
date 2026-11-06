package group6.oop.bomberman.util;

public class ScoreEntry {
    private String name;
    private int score;
    private int level;

    public ScoreEntry(String name, int score, int level) {
        this.name = name;
        this.score = score;
        this.level = level;
    }

    public String getName() { return name; }
    public int getScore() { return score; }
    public int getLevel() { return level; }
}
