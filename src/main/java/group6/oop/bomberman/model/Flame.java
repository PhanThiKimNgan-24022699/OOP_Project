package group6.oop.bomberman.model;

import group6.oop.bomberman.component.GameObj;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

public class Flame extends GameObj {

    private static final long DURATION = 400_000_000L;

    private final long startTime;

    private final Set<GameObj> hitObjects =
            Collections.newSetFromMap(new IdentityHashMap<>());

    public Flame(int col, int row) {
        super(col, row);

        startTime = System.nanoTime();
    }

    @Override
    public void update() {

        if (System.nanoTime() - startTime >= DURATION) {
            remove();
        }
    }

    public boolean markHit(GameObj obj) {

        return hitObjects.add(obj);
    }

    @Override
    public void render(GraphicsContext gc) {

        gc.setFill(Color.ORANGERED);

        gc.fillRect(
                x + 3,
                y + 3,
                TILE_SIZE - 6,
                TILE_SIZE - 6
        );

        gc.setFill(Color.YELLOW);

        gc.fillRect(
                x + 10,
                y + 10,
                TILE_SIZE - 20,
                TILE_SIZE - 20
        );
    }
}
