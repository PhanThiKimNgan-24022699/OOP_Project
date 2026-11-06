package group6.oop.bomberman.model;

import group6.oop.bomberman.component.GameObj;
import group6.oop.bomberman.component.StaticObj;
import group6.oop.bomberman.module.map.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Bomb extends GameObj {

    private static final long EXPLOSION_DELAY = 2_000_000_000L;

    private final Map map;
    private final long placedTime;

    private boolean exploded = false;

    public Bomb(int col, int row, Map map) {
        super(col, row);

        this.map = map;
        this.placedTime = System.nanoTime();
    }

    @Override
    public void update() {

        // Kiểm tra thời gian kể từ khi đặt bom
        if (!exploded
                && System.nanoTime() - placedTime >= EXPLOSION_DELAY) {

            explode();
        }
    }

    // Xử lý khi bom phát nổ
    private void explode() {

        exploded = true;

        int col = getCol();
        int row = getRow();

        // Tạo lửa tại vị trí đặt bom.
        map.addObject(new Flame(col, row));

        // Lửa lan theo 4 hướng
        spreadFire(0, -1); // Lên
        spreadFire(0, 1);  // Xuống
        spreadFire(-1, 0); // Trái
        spreadFire(1, 0);  // Phải

        // Xóa bom sau khi phát nổ
        remove();
    }

    // Xử lý lửa lan theo 1 hướng
    private void spreadFire(int dx, int dy) {

        int col = getCol() + dx;
        int row = getRow() + dy;

        // Kiểm tra giới hạn bản đồ
        if (col < 0 || row < 0
                || col * TILE_SIZE >= map.getWidth()
                || row * TILE_SIZE >= map.getHeight()) {

            return;
        }

        // Lấy ô bản đồ tại vị trí lửa chuẩn bị lan đến
        StaticObj tile = map.getTile(col, row);

        // Nếu gặp tường, lửa bị chặn.
        if (tile instanceof Wall) {
            return;
        }

        // Nếu gặp gạch, phá gạch và dừng lan theo hướng đó.
        if (tile instanceof Brick) {

            map.destroyBrick(col, row);

            // Lửa xuất hiện tại vị trí viên gạch vừa bị phá.
            map.addObject(new Flame(col, row));

            return;
        }

        // Nếu là ô trống hoặc Portal, lửa tiếp tục lan đến.
        map.addObject(new Flame(col, row));
    }

    // Vẽ hình ảnh quả bom.
    @Override
    public void render(GraphicsContext gc) {

        gc.setFill(Color.BLACK);

        gc.fillOval(
                x + 3,
                y + 3,
                TILE_SIZE - 6,
                TILE_SIZE - 6
        );

        gc.setFill(Color.ORANGE);

        gc.fillOval(
                x + 10,
                y + 10,
                TILE_SIZE - 20,
                TILE_SIZE - 20
        );
    }
}
