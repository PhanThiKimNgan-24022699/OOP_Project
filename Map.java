package group6.oop.bomberman;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
public class Map {
    private int level;
    private int rows;
    private int cols;
    private final List<GameObj> objects = new ArrayList<>();
    // đọc file ở resources
    public void loadMap(String filePath) {
        objects.clear();
        InputStream in = Map.class.getResourceAsStream(filePath);
        if (in == null) {
            throw new RuntimeException("Không tìm thấy file bản đồ: " + filePath);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            // Dòng đầu: số màn, số hàng, số cột
            String[] first = reader.readLine().trim().split("\\s+");
            level = Integer.parseInt(first[0]);
            rows = Integer.parseInt(first[1]);
            cols = Integer.parseInt(first[2]);
            // Các dòng sau: từng hàng của bản đồ
            for (int row = 0; row < rows; row++) {
                String line = reader.readLine();
                if (line == null) break;
                for (int col = 0; col < cols && col < line.length(); col++) {
                    GameObj obj = EntityFactory.create(line.charAt(col), col, row);
                    if (obj != null) {
                        objects.add(obj);
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Lỗi khi đọc file bản đồ: " + filePath, e);
        }
    }
    public void addObject(GameObj obj) { objects.add(obj); }
    public void removeObject(GameObj obj) { objects.remove(obj); }
    public void update() {
        for (GameObj obj : new ArrayList<>(objects)) {
            obj.update();
        }
        objects.removeIf(GameObj::isRemoved);
    }
    public void render(GraphicsContext gc) {
        gc.setFill(Color.FORESTGREEN);
        gc.fillRect(0, 0, getWidth(), getHeight());
        // Vẽ từng đối tượng
        for (GameObj obj : objects) {
            obj.render(gc);
        }
    }
    public int getLevel() { return level; }
    public int getWidth() { return cols * GameObj.TILE_SIZE; }
    public int getHeight() { return rows * GameObj.TILE_SIZE; }
    public List<GameObj> getObjects() { return objects; }
}