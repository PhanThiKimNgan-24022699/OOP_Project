package group6.oop.bomberman.model;

import group6.oop.bomberman.component.GameObj;
import group6.oop.bomberman.component.StaticObj;
import group6.oop.bomberman.module.map.Map;
import group6.oop.bomberman.util.SoundManager;
import javafx.scene.canvas.GraphicsContext;

public class Bomb extends GameObj {

    private static final long EXPLOSION_DELAY = 2_000_000_000L;

    private final Map map;
    private final long placedTime;

    private boolean exploded = false;

    public Bomb(int col, int row, Map map) {
        super(col, row);

        this.map = map;
        this.placedTime = System.nanoTime();
        this.image = load("item_bomb.png");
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
        SoundManager.getInstance().playExplosion();
        int col = getCol();
        int row = getRow();

        map.addObject(new Flame(col, row));

        spreadFire(0, -1);
        spreadFire(0, 1);
        spreadFire(-1, 0);
        spreadFire(1, 0);

        remove();
    }

    private void spreadFire(int dx, int dy) {

        int col = getCol() + dx;
        int row = getRow() + dy;

        if (col < 0 || row < 0
                || col * TILE_SIZE >= map.getWidth()
                || row * TILE_SIZE >= map.getHeight()) {
            return;
        }

        StaticObj tile = map.getTile(col, row);

        if (tile instanceof Wall) {
            return;
        }

        if (tile instanceof Brick) {
            map.destroyBrick(col, row);
            map.addObject(new Flame(col, row));
            return;
        }

        map.addObject(new Flame(col, row));
    }

    @Override
    public void render(GraphicsContext gc) {
        if (image != null) {
            gc.drawImage(
                    image,
                    x,
                    y,
                    TILE_SIZE,
                    TILE_SIZE
            );
        } else {
            gc.setFill(javafx.scene.paint.Color.BLACK);
            gc.fillOval(
                    x + 3,
                    y + 3,
                    TILE_SIZE - 6,
                    TILE_SIZE - 6
            );
        }
    }
}
