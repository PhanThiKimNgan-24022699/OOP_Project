
package group6.oop.bomberman;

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
        if (!exploded
                && System.nanoTime() - placedTime >= EXPLOSION_DELAY) {
            explode();
        }
    }

    private void explode() {
        exploded = true;

        int col = getCol();
        int row = getRow();

        // Lửa xuất hiện ngay tại vị trí bom
        map.addObject(new Flame(col, row));

        //lan theo bốn hướng
        spreadFire(0, -1); // Lên
        spreadFire(0, 1);  // Xuống
        spreadFire(-1, 0); // Trái
        spreadFire(1, 0);  // Phải

        remove();
    }

    private void spreadFire(int dx, int dy) {
        int col = getCol() + dx;
        int row = getRow() + dy;

        // Mỗi hướng chỉ xét ô liền kề
        if (col < 0 || row < 0
                || col * TILE_SIZE >= map.getWidth()
                || row * TILE_SIZE >= map.getHeight()) {
            return;
        }

        for (GameObj obj : map.getObjects()) {
            if (obj.isRemoved()) {
                continue;
            }

            if (obj.getCol() != col || obj.getRow() != row) {
                continue;
            }

            //Tường chặn lửa
            if (obj instanceof Wall) {
                return;
            }

            // Gạch bị phá, lửa không lan xa hơn theo hướng này
            if (obj instanceof Brick) {
                ((Brick) obj).destroy();
                map.addObject(new Flame(col, row));
                return;
            }
        }

        //lửa lan sang ô trống
        map.addObject(new Flame(col, row));
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.BLACK);
        gc.fillOval(x + 3, y + 3,
                TILE_SIZE - 6, TILE_SIZE - 6);

        gc.setFill(Color.ORANGE);
        gc.fillOval(x + 10, y + 10,
                TILE_SIZE - 20, TILE_SIZE - 20);
    }
}
