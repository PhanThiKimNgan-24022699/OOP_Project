
package group6.oop.bomberman;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Flame extends GameObj {

    private static final long DURATION = 400_000_000L;
    private final long startTime;

    public Flame(int col, int row) {
        super(col, row);
        this.startTime = System.nanoTime();
    }

    @Override
    public void update() {
        if (System.nanoTime() - startTime >= DURATION) {
            remove();
        }
    }

    @Override
    public void render(GraphicsContext gc) {
        gc.setFill(Color.ORANGERED);
        gc.fillRect(x + 3, y + 3,
                TILE_SIZE - 6, TILE_SIZE - 6);

        gc.setFill(Color.YELLOW);
        gc.fillRect(x + 10, y + 10,
                TILE_SIZE - 20, TILE_SIZE - 20);
    }
}
