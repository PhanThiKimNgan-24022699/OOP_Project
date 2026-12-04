package group6.oop.bomberman.model;

import group6.oop.bomberman.component.Direction;
import group6.oop.bomberman.component.GameObj;
import group6.oop.bomberman.module.map.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;

public class Player extends PlayerObj {

    private static final double HITBOX_INSET = 6.0;

    private static final double ALIGN_TOLERANCE = 16.0;

    private List<GameObj> worldObjects;
    private Map map;

    private double worldWidth;
    private double worldHeight;

    private int health = 3;

    private static final long INVULNERABLE_TIME =
            1_000_000_000L;

    private long lastDamageTime = 0;
    private int bombCount = 1;
    private int flameRange = 1;
    private long moveInterval = 180_000_000L;

    private static final int MAX_HEALTH = 3;

    // Khiên: chặn 1 lần trúng đòn
    private boolean hasShield = false;                        // đang có khiên không
    private long shieldBrokenAt = 0;                          // thời điểm khiên vỡ (nano giây)
    private static final long SHIELD_GRACE = 1_000_000_000L;  // bất tử 1 giây sau khi vỡ

    // Giày nhảy
    private int jumpCharges = 0;                              // số lượt nhảy còn lại

    public Player(int col, int row) {
        super(col, row, 1);

        color = Color.ORANGE;
    }

    public void setWorld(
            List<GameObj> objects,
            double width,
            double height
    ) {
        this.worldObjects = objects;
        this.worldWidth = width;
        this.worldHeight = height;
    }

    public void setMap(Map map) {
        this.map = map;
    }

    public void moveContinuous(
            Direction newDirection,
            double deltaTime
    ) {

        if (newDirection == null || isDead() || deltaTime <= 0) {
            return;
        }

        direction = newDirection;

        double speed = TILE_SIZE /
                (moveInterval / 1_000_000_000.0);

        double distance = speed * deltaTime;

        switch (newDirection) {

            case LEFT:
            case RIGHT:

                alignVertically(speed, deltaTime);

                moveHorizontal(
                        newDirection == Direction.LEFT
                                ? -distance : distance
                );

                break;

            case UP:
            case DOWN:

                alignHorizontally(speed, deltaTime);

                moveVertical(
                        newDirection == Direction.UP
                                ? -distance : distance
                );

                break;
        }
    }

    private void alignVertically(
            double speed,
            double deltaTime
    ) {

        double targetY =
                Math.round(y / TILE_SIZE) * TILE_SIZE;

        double difference = targetY - y;

        if (Math.abs(difference) < 0.01
                || Math.abs(difference) > ALIGN_TOLERANCE) {
            return;
        }

        double correction = Math.min(
                Math.abs(difference),
                speed * deltaTime
        );

        double nextY = y + Math.signum(difference) * correction;

        if (canOccupy(x, nextY)) {
            y = nextY;
        }
    }

    private void alignHorizontally(
            double speed,
            double deltaTime
    ) {

        double targetX =
                Math.round(x / TILE_SIZE) * TILE_SIZE;

        double difference = targetX - x;

        if (Math.abs(difference) < 0.01
                || Math.abs(difference) > ALIGN_TOLERANCE) {
            return;
        }

        double correction = Math.min(
                Math.abs(difference),
                speed * deltaTime
        );

        double nextX = x + Math.signum(difference) * correction;

        if (canOccupy(nextX, y)) {
            x = nextX;
        }
    }

    private void moveHorizontal(double distance) {

        if (distance == 0) {
            return;
        }

        double nextX = x + distance;

        if (canOccupy(nextX, y)) {
            x = nextX;
        }
    }

    private void moveVertical(double distance) {

        if (distance == 0) {
            return;
        }

        double nextY = y + distance;

        if (canOccupy(x, nextY)) {
            y = nextY;
        }
    }

    private boolean canOccupy(double nextX, double nextY) {

        double left = nextX + HITBOX_INSET;
        double right = nextX + TILE_SIZE - HITBOX_INSET - 0.001;

        double top = nextY + HITBOX_INSET;
        double bottom = nextY + TILE_SIZE - HITBOX_INSET - 0.001;

        if (left < 0 || top < 0
                || right >= worldWidth
                || bottom >= worldHeight) {
            return false;
        }

        if (map != null) {

            int leftCol = (int) (left / TILE_SIZE);
            int rightCol = (int) (right / TILE_SIZE);

            int topRow = (int) (top / TILE_SIZE);
            int bottomRow = (int) (bottom / TILE_SIZE);

            if (map.isBlocked(leftCol, topRow)
                    || map.isBlocked(rightCol, topRow)
                    || map.isBlocked(leftCol, bottomRow)
                    || map.isBlocked(rightCol, bottomRow)) {

                return false;
            }
        }

        if (worldObjects != null) {

            for (GameObj obj : worldObjects) {

                if (obj == this || obj.isRemoved()) {
                    continue;
                }

                if (!(obj instanceof Bomb)) {
                    continue;
                }

                boolean currentlyOverlapping = overlaps(
                        x + HITBOX_INSET,
                        y + HITBOX_INSET,
                        TILE_SIZE - 2 * HITBOX_INSET,
                        TILE_SIZE - 2 * HITBOX_INSET,
                        obj.getX(),
                        obj.getY(),
                        TILE_SIZE,
                        TILE_SIZE
                );

                if (currentlyOverlapping) {
                    continue;
                }
                boolean hitBomb = overlaps(
                        left,
                        top,
                        right - left,
                        bottom - top,
                        obj.getX(),
                        obj.getY(),
                        TILE_SIZE,
                        TILE_SIZE
                );

                if (hitBomb) {
                    return false;
                }
            }
        }

        return true;
    }

    private boolean overlaps(
            double x1, double y1, double w1, double h1,
            double x2, double y2, double w2, double h2
    ) {

        return x1 < x2 + w2
                && x1 + w1 > x2
                && y1 < y2 + h2
                && y1 + h1 > y2;
    }

    public void takeDamage() {
        if (isDead()) {
            return;
        }

        long now = System.nanoTime();

        // Vừa mất máu chưa quá 1 giây: đang bất tử, bỏ qua (không tốn khiên)
        if (now - lastDamageTime < INVULNERABLE_TIME) {
            return;
        }

        // Có khiên thì khiên chịu đòn thay
        if (blockDamage()) {
            return;
        }

        health--;

        lastDamageTime = now;

        System.out.println(
                "Player mất máu! Máu còn lại: " + health
        );

        if (health <= 0) {
            System.out.println("PLAYER GAME OVER!");
        }
    }

    public int getHealth() {
        return health;
    }

    public boolean isDead() {
        return health <= 0;
    }

    public void increaseSpeed() {
        if (moveInterval > 80_000_000L) {
            moveInterval -= 40_000_000L;
        }
    }

    public void increaseHealth() {
        if (health < MAX_HEALTH) {
            health++;
        }
    }

    public void increaseBombCount() {
        bombCount++;
    }

    public void increaseFlameRange() {
        flameRange++;
    }


    public int getBombCount() {
        return bombCount;
    }

    public int getFlameRange() {
        return flameRange;
    }

    public void giveShield() {
        hasShield = true;
    }

    public boolean hasShield() {
        return hasShield;
    }

    // Trả về true nếu lần trúng đòn này bị chặn (không mất máu)
    public boolean blockDamage() {
        long now = System.nanoTime();

        // Khiên vừa vỡ chưa quá 1 giây thì vẫn được bảo vệ
        if (shieldBrokenAt != 0 && now - shieldBrokenAt < SHIELD_GRACE) {
            return true;
        }

        // Có khiên: dùng khiên, khiên vỡ
        if (hasShield) {
            hasShield = false;
            shieldBrokenAt = now;
            return true;
        }

        return false;   // không có khiên, mất máu như bình thường
    }

    public long getMoveInterval() {
        return moveInterval;
    }

    @Override
    public void move() {
    }

    @Override
    public void update() {
    }

    @Override
    public void render(GraphicsContext gc) {
        if (isDead()) {
            return;
        }

        boolean invulnerable =
                System.nanoTime() - lastDamageTime
                        < INVULNERABLE_TIME;

        if (invulnerable
                && (System.currentTimeMillis() / 100) % 2 == 0) {
            return;
        }

        gc.setFill(Color.ORANGE);

        gc.fillOval(
                x + 4,
                y + 4,
                TILE_SIZE - 8,
                TILE_SIZE - 8
        );

        gc.setFill(Color.BLACK);

        switch (direction) {

            case UP:
                gc.fillOval(x + 9, y + 7, 4, 4);
                gc.fillOval(x + 19, y + 7, 4, 4);
                break;

            case DOWN:
                gc.fillOval(x + 9, y + 21, 4, 4);
                gc.fillOval(x + 19, y + 21, 4, 4);
                break;

            case LEFT:
                gc.fillOval(x + 7, y + 10, 4, 4);
                gc.fillOval(x + 7, y + 20, 4, 4);
                break;

            case RIGHT:
                gc.fillOval(x + 21, y + 10, 4, 4);
                gc.fillOval(x + 21, y + 20, 4, 4);
                break;
        }
    }

    public void addJumps(int n) {
        jumpCharges += n;
    }

    public int getJumpCharges() {
        return jumpCharges;
    }

    public void useJump() {
        if (jumpCharges > 0) {
            jumpCharges--;
        }
    }

    // Đặt nhân vật thẳng tới ô (col, row)
    public void jumpTo(int col, int row) {
        x = col * TILE_SIZE;
        y = row * TILE_SIZE;
    }
}
