package group6.oop.bomberman.component;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
public abstract class GameObj {
    // Kích thước một ô trên màn hình
    public static final int TILE_SIZE = 32;
    protected double x;          //vị trí ngang
    protected double y;         // vị trí dọc
    protected Image image;
    protected Color color = Color.GRAY;
    protected boolean removed = false;
    // Bộ nhớ đệm: mỗi ảnh chỉ nạp từ ổ đĩa 1 lần
    private static final java.util.Map<String, Image> CACHE = new java.util.HashMap<>();

    // Nạp ảnh từ thư mục resources/images. Không thấy file thì trả về null.
    protected static Image load(String name) {
        if (CACHE.containsKey(name)) {
            return CACHE.get(name);
        }
        java.io.InputStream in = GameObj.class.getResourceAsStream("/images/" + name);
        Image img = (in == null) ? null : new Image(in);
        CACHE.put(name, img);
        return img;
    }
    public GameObj(int col, int row) {
        this.x = col * TILE_SIZE;
        this.y = row * TILE_SIZE;
    }
    public abstract void update();
    public void render(GraphicsContext gc) {
        if (image != null) {
            gc.drawImage(image, x, y, TILE_SIZE, TILE_SIZE);
        } else {
            gc.setFill(color);
            gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        }
    }
    // Kiểm tra hai đối tượng có chồng lên nhau không
    public boolean collidesWith(GameObj other) {
        return x < other.x + TILE_SIZE && x + TILE_SIZE > other.x
                && y < other.y + TILE_SIZE && y + TILE_SIZE > other.y;
    }
    // Xử lý khi bị va chạm;
    public void onCollision(GameObj other) {
    }
    public int getCol() { return (int) ((x + TILE_SIZE / 2.0) / TILE_SIZE); }
    public int getRow() { return (int) ((y + TILE_SIZE / 2.0) / TILE_SIZE); }
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
    public boolean isRemoved() { return removed; }
    public void remove() { removed = true; }
}
