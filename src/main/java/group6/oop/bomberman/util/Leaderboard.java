package group6.oop.bomberman.util;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

public class Leaderboard {
    private static final int MAX_ENTRIES = 10;

    private final String fileName;                       // file lưu điểm
    private ArrayList<ScoreEntry> entries = new ArrayList<>();

    // Game dùng: lưu vào scores.txt
    public Leaderboard() {
        this("scores.txt");
    }

    // Test dùng: lưu vào file riêng để không đụng điểm thật
    public Leaderboard(String fileName) {
        this.fileName = fileName;
    }

    public void load() {
        entries.clear();
        File file = new File(fileName);
        if (!file.exists()) {
            return;
        }
        try {
            Scanner sc = new Scanner(file);
            while (sc.hasNext()) {
                String name = sc.next();
                if (!sc.hasNextInt()) break;
                int score = sc.nextInt();
                if (!sc.hasNextInt()) break;
                int level = sc.nextInt();
                entries.add(new ScoreEntry(name, score, level));
            }
            sc.close();
        } catch (FileNotFoundException e) {
            System.out.println("Khong doc duoc file diem");
        }
    }

    public void save() {
        try {
            PrintWriter writer = new PrintWriter(fileName);
            for (ScoreEntry e : entries) {
                writer.println(e.getName() + " " + e.getScore() + " " + e.getLevel());
            }
            writer.close();
        } catch (FileNotFoundException e) {
            System.out.println("Khong ghi duoc file diem");
        }
    }

    public void addScore(String name, int score, int level) {
        if (name == null || name.trim().isEmpty()) {
            name = "NoName";
        }
        name = name.trim().replace(" ", "_");

        load();

        int viTri = -1;
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).getName().equalsIgnoreCase(name)) {
                viTri = i;
                break;
            }
        }

        if (viTri == -1) {
            entries.add(new ScoreEntry(name, score, level));
        } else if (score > entries.get(viTri).getScore()) {
            entries.set(viTri, new ScoreEntry(name, score, level));
        }

        sortDescending();
        while (entries.size() > MAX_ENTRIES) {
            entries.remove(entries.size() - 1);
        }
        save();
    }

    private void sortDescending() {
        for (int i = 0; i < entries.size() - 1; i++) {
            for (int j = 0; j < entries.size() - 1 - i; j++) {
                if (entries.get(j).getScore() < entries.get(j + 1).getScore()) {
                    ScoreEntry tmp = entries.get(j);
                    entries.set(j, entries.get(j + 1));
                    entries.set(j + 1, tmp);
                }
            }
        }
    }

    public String toText() {
        String text = "";
        for (int i = 0; i < entries.size(); i++) {
            ScoreEntry e = entries.get(i);
            text += (i + 1) + ". " + e.getName() + " - " + e.getScore() + " diem (man " + e.getLevel() + ")\n";
        }
        return text;
    }

    public ArrayList<ScoreEntry> getEntries() {
        load();
        return entries;
    }

    public int getTopScore() {
        load();
        if (entries.isEmpty()) {
            return 0;
        }
        return entries.get(0).getScore();
    }
}
