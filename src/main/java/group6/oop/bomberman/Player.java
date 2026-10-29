package group6.oop.bomberman;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;

public class Player extends PlayerObj {

    private static final double DEFAULT_SPEED = 2.0;

    private boolean movingUp;
    private boolean movingDown;
    private boolean movingLeft;
    private boolean movingRight;

    // Các đối tượng trong thế giới game
    private List<GameObj> worldObjects;

    // Kích thước bản đồ
    private double worldWidth;
    private double worldHeight;

    public Player(int col, int row) {
        super(col, row, DEFAULT_SPEED);
        color = Color.ORANGE;
    }

    // Nhận danh sách đối tượng và kích thước bản đồ
    public void setWorld(List<GameObj> objects,
                         double width,
                         double height) {
        this.worldObjects = objects;
        this.worldWidth = width;
        this.worldHeight = height;
    }

    // Bật hoặc tắt trạng thái di chuyển theo từng hướng
    public void setMoving(Direction direction, boolean moving) {
        switch (direction) {
            case UP:
                movingUp = moving;
                break;
            case DOWN:
                movingDown = moving;
                break;
            case LEFT:
                movingLeft = moving;
                break;
            case RIGHT:
                movingRight = moving;
                break;
        }
    }

    @Override
    public void move() {
        double dx = 0;
        double dy = 0;

        if (movingUp) {
            dy -= speed;
            direction = Direction.UP;
        }

        if (movingDown) {
            dy += speed;
            direction = Direction.DOWN;
        }

        if (movingLeft) {
            dx -= speed;
            direction = Direction.LEFT;
        }

        if (movingRight) {
            dx += speed;
            direction = Direction.RIGHT;
        }

        // Chuẩn hóa tốc độ khi di chuyển chéo
        if (dx != 0 && dy != 0) {
            dx /= Math.sqrt(2);
            dy /= Math.sqrt(2);
        }

        // Xử lý từng trục để nhân vật có thể trượt dọc tường
        moveX(dx);
        moveY(dy);
    }

    private void moveX(double dx) {
        if (dx == 0) {
            return;
        }

        double nextX = x + dx;

        // Không cho nhân vật ra ngoài biên ngang
        if (nextX < 0
                || nextX + GameObj.TILE_SIZE > worldWidth) {
            return;
        }

        if (canMoveTo(nextX, y)) {
            x = nextX;
        }
    }

    private void moveY(double dy) {
        if (dy == 0) {
            return;
        }

        double nextY = y + dy;

        // Không cho nhân vật ra ngoài biên dọc
        if (nextY < 0
                || nextY + GameObj.TILE_SIZE > worldHeight) {
            return;
        }

        if (canMoveTo(x, nextY)) {
            y = nextY;
        }
    }

    // Kiểm tra vị trí tiếp theo có va chạm vật cản không

    private boolean canMoveTo(double nextX, double nextY) {
        if (worldObjects == null) {
            return true;
        }

        double inset = 5;
        double left = nextX + inset;
        double right = nextX + GameObj.TILE_SIZE - inset;
        double top = nextY + inset;
        double bottom = nextY + GameObj.TILE_SIZE - inset;

        for (GameObj obj : worldObjects) {
            if (obj == this || obj.isRemoved()) {
                continue;
            }

            if (obj instanceof Bomb) {
                // Vùng va chạm hiện tại của player
                boolean currentlyOverlapping =
                        x + inset < obj.x + GameObj.TILE_SIZE
                                && x + GameObj.TILE_SIZE - inset > obj.x
                                && y + inset < obj.y + GameObj.TILE_SIZE
                                && y + GameObj.TILE_SIZE - inset > obj.y;

                if (currentlyOverlapping) {
                    continue;
                }

                boolean hitBomb =
                        nextX + inset < obj.x + GameObj.TILE_SIZE
                                && nextX + GameObj.TILE_SIZE - inset > obj.x
                                && nextY + inset < obj.y + GameObj.TILE_SIZE
                                && nextY + GameObj.TILE_SIZE - inset > obj.y;

                if (hitBomb) {
                    return false;
                }
            }


            if (obj instanceof StaticObj
                    && !((StaticObj) obj).isPassable()) {

                double objLeft = obj.x;
                double objRight = obj.x + GameObj.TILE_SIZE;
                double objTop = obj.y;
                double objBottom = obj.y + GameObj.TILE_SIZE;

                boolean collision =
                        left < objRight
                                && right > objLeft
                                && top < objBottom
                                && bottom > objTop;

                if (collision) {
                    return false;
                }
            }
        }

        return true;
    }


    @Override
    public void update() {
        move();
    }

    @Override
    public void render(GraphicsContext gc) {

        // Vẽ thân nhân vật
        gc.setFill(Color.ORANGE);
        gc.fillOval(
                x + 4,
                y + 4,
                GameObj.TILE_SIZE - 8,
                GameObj.TILE_SIZE - 8
        );

        // Vẽ mắt nhân vật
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
}
