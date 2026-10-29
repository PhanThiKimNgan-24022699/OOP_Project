package group6.oop.bomberman;

import javafx.scene.canvas.GraphicsContext;

import java.io.InputStream;
import java.util.Scanner;

public class Map {
    private int level, rows, cols;
    private StaticObj[][] tiles;
    private int playerCol, playerRow;
    public void loadMap(String path) {
        InputStream file = Map.class.getResourceAsStream(path);
        Scanner sc = new Scanner(file);

        level = sc.nextInt();
        rows = sc.nextInt();
        cols = sc.nextInt();
        sc.nextLine();

        System.out.println("Man: " + level + ", so hang: " + rows + ", so cot: " + cols);
        tiles = new StaticObj[rows][cols];
        for (int r = 0; r < rows; r++) {
            String line = sc.nextLine();
            for (int c = 0; c < cols; c++) {
                char ch = line.charAt(c);
                if (ch == '#') {
                    tiles[r][c] = new Wall(c, r);
                } else if (ch == '*') {
                    tiles[r][c] = new Brick(c, r);
                } else if (ch == 'x') {
                    Brick b = new Brick(c, r);
                    b.setHidden(new Portal(c, r));
                    tiles[r][c] = b;
                } else if (ch == 'p') {
                    playerCol = c;
                    playerRow = r;
                    tiles[r][c] = new Grass(c, r);
                } else {
                    tiles[r][c] = new Grass(c, r);
                }
            }
        }
        sc.close();
    }
    public int getWidth() {
        return cols * GameObj.TILE_SIZE;
    }
    public int getHeight() {
        return rows * GameObj.TILE_SIZE;
    }
    public void update() {
        // sẽ viết sau
    }

    public void render(GraphicsContext gc) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                tiles[r][c].render(gc);
            }
        }
    }
    public static void main(String[] args) {
        Map m = new Map();
        m.loadMap("/levels/level1.txt");
        int dem = 0;
        for (int r = 0; r < m.rows; r++) {
            for (int c = 0; c < m.cols; c++) {
                if (m.tiles[r][c] instanceof Wall) {
                    dem++;
                }
            }
        }
        System.out.println("So o tuong: " + dem);
        System.out.println("Nguoi choi o cot " + m.playerCol + ", hang " + m.playerRow);
    }

}
