package group6.oop.bomberman;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Map {

    private int level;
    private int rows;
    private int cols;

    private StaticObj[][] tiles;

    // Danh sách quản lý tất cả đối tượng trong game
    private final List<GameObj> objects = new ArrayList<>();

    // Vị trí xuất hiện của Player
    private int playerCol;
    private int playerRow;

    // Hệ thống tính điểm
    private int score = 0;

    // Điểm nhận được khi phá một viên gạch
    private static final int BRICK_SCORE = 10;

    // Đọc file bản đồ trong resources
    public void loadMap(String filePath) {
        objects.clear();
        score = 0;

        InputStream in = Map.class.getResourceAsStream(filePath);

        if (in == null) {
            throw new RuntimeException(
                    "Không tìm thấy file bản đồ: " + filePath
            );
        }

        try (BufferedReader reader =
                     new BufferedReader(new InputStreamReader(in))) {

            // Dòng đầu: số màn, số hàng, số cột
            String header = reader.readLine();

            if (header == null) {
                throw new RuntimeException("File bản đồ rỗng!");
            }

            String[] first = header.trim().split("\\s+");

            level = Integer.parseInt(first[0]);
            rows = Integer.parseInt(first[1]);
            cols = Integer.parseInt(first[2]);

            tiles = new StaticObj[rows][cols];

            // Đọc từng hàng của bản đồ
            for (int row = 0; row < rows; row++) {

                String line = reader.readLine();

                if (line == null) {
                    line = "";
                }

                for (int col = 0; col < cols; col++) {

                    char ch = col < line.length()
                            ? line.charAt(col)
                            : '#';

                    StaticObj obj;

                    if (ch == '#') {
                        obj = new Wall(col, row);

                    } else if (ch == '*') {
                        obj = new Brick(col, row);

                    } else if (ch == 'x') {
                        Brick brick = new Brick(col, row);
                        brick.setHidden(new Portal(col, row));
                        obj = brick;

                    } else if (ch == 'p') {
                        playerCol = col;
                        playerRow = row;
                        obj = new Grass(col, row);

                    } else {
                        obj = new Grass(col, row);
                    }

                    // Lưu vào mảng bản đồ
                    tiles[row][col] = obj;

                    // Đưa vào danh sách đối tượng
                    objects.add(obj);
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(
                    "Lỗi khi đọc file bản đồ: " + filePath, e
            );
        }
    }

    public void addObject(GameObj obj) {
        if (obj != null && !objects.contains(obj)) {
            objects.add(obj);
        }
    }

    // Xóa một đối tượng khỏi danh sách
    public void removeObject(GameObj obj) {
        objects.remove(obj);
    }

    // Lấy danh sách đối tượng
    public List<GameObj> getObjects() {
        return objects;
    }

    // Lấy ô bản đồ tại vị trí cột, hàng
    public StaticObj getTile(int col, int row) {
        if (row < 0 || row >= rows
                || col < 0 || col >= cols) {
            return null;
        }

        return tiles[row][col];
    }

    // Cập nhật các đối tượng trong game
    public void update() {

        // Dùng bản sao để tránh lỗi khi Bomb thêm Flame
        for (GameObj obj : new ArrayList<>(objects)) {
            if (!obj.isRemoved()) {
                obj.update();
            }
        }

        // Xóa đối tượng đã bị loại bỏ khỏi game
        Iterator<GameObj> iterator = objects.iterator();

        while (iterator.hasNext()) {
            GameObj obj = iterator.next();

            if (obj.isRemoved()
                    && !(obj instanceof StaticObj)) {
                iterator.remove();
            }
        }
    }

    // Vẽ bản đồ và các đối tượng
    public void render(GraphicsContext gc) {

        gc.setFill(Color.FORESTGREEN);
        gc.fillRect(0, 0, getWidth(), getHeight());

        for (GameObj obj : objects) {
            if (!obj.isRemoved()) {
                obj.render(gc);
            }
        }
    }

    // Lấy cấp độ hiện tại
    public int getLevel() {
        return level;
    }

    public int getWidth() {
        return cols * GameObj.TILE_SIZE;
    }

    public int getHeight() {
        return rows * GameObj.TILE_SIZE;
    }

    // Lấy điểm hiện tại
    public int getScore() {
        return score;
    }

    // Kiểm tra ô có bị chặn hay không
    public boolean isBlocked(int c, int r) {

        if (r < 0 || r >= rows
                || c < 0 || c >= cols) {
            return true;
        }

        return !tiles[r][c].isPassable();
    }

    // Kiểm tra vị trí mới của Player có thể di chuyển đến không
    public boolean canMoveTo(double x, double y) {

        int size = GameObj.TILE_SIZE;

        int left = (int) (x / size);
        int right = (int) ((x + size - 1) / size);
        int top = (int) (y / size);
        int bottom = (int) ((y + size - 1) / size);

        if (isBlocked(left, top)) {
            return false;
        }

        if (isBlocked(right, top)) {
            return false;
        }

        if (isBlocked(left, bottom)) {
            return false;
        }

        if (isBlocked(right, bottom)) {
            return false;
        }

        return true;
    }

    // Phá gạch và cộng điểm
    public void destroyBrick(int c, int r) {

        if (r < 0 || r >= rows
                || c < 0 || c >= cols) {
            return;
        }

        // Chỉ cộng điểm nếu ô hiện tại thực sự là Brick
        if (tiles[r][c] instanceof Brick) {

            Brick brick = (Brick) tiles[r][c];

            // Cộng điểm một lần khi viên gạch bị phá
            score += BRICK_SCORE;

            // Xóa viên gạch khỏi danh sách đối tượng
            objects.remove(brick);

            StaticObj replacement;

            // Khôi phục Portal nếu có Portal ẩn
            if (brick.getHidden() != null) {
                replacement = brick.getHidden();
            } else {
                replacement = new Grass(c, r);
            }

            // Cập nhật lại bản đồ
            tiles[r][c] = replacement;
            objects.add(replacement);
        }
    }

    public int getPlayerCol() {
        return playerCol;
    }

    public int getPlayerRow() {
        return playerRow;
    }
}
