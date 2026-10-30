package group6.oop.bomberman;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;

public class Player extends PlayerObj {

    private static final int MOVE_DISTANCE = GameObj.TILE_SIZE;

    // Các đối tượng trong game
    private List<GameObj> worldObjects;

    // Kích thước bản đồ
    private double worldWidth;
    private double worldHeight;

    public Player(int col, int row) {
        super(col, row, 1);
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

    // Di chuyển đúng một ô theo hướng được nhấn.
    public void moveOneTile(Direction newDirection) {

        if (newDirection == null) {
            return;
        }

        // Cập nhật hướng nhìn của nhân vật.
        direction = newDirection;

        double nextX = x + newDirection.getDx() * MOVE_DISTANCE;
        double nextY = y + newDirection.getDy() * MOVE_DISTANCE;

        // Kiểm tra giới hạn bản đồ.
        if (nextX < 0
                || nextY < 0
                || nextX + GameObj.TILE_SIZE > worldWidth
                || nextY + GameObj.TILE_SIZE > worldHeight) {
            return;
        }

        // Chỉ di chuyển nếu vị trí mới không bị vật cản
        if (canMoveTo(nextX, nextY)) {
            x = nextX;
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

            // Kiểm tra va chạm với bom.
            if (obj instanceof Bomb) {

                // Nếu Player đang đứng trong quả bom thì được phép rời đi.
                boolean currentlyOverlapping =
                        x + inset < obj.x + GameObj.TILE_SIZE
                                && x + GameObj.TILE_SIZE - inset > obj.x
                                && y + inset < obj.y + GameObj.TILE_SIZE
                                && y + GameObj.TILE_SIZE - inset > obj.y;

                if (currentlyOverlapping) {
                    continue;
                }

                boolean hitBomb =
                        left < obj.x + GameObj.TILE_SIZE
                                && right > obj.x
                                && top < obj.y + GameObj.TILE_SIZE
                                && bottom > obj.y;

                if (hitBomb) {
                    return false;
                }
            }

            // Kiểm tra va chạm với tường và gạch.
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

    // Không cần di chuyển liên tục trong game loop nữa.
    @Override
    public void move() {
        // Player chỉ di chuyển khi người chơi nhấn phím.
    }

    @Override
    public void update() {
        // Không xử lý di chuyển liên tục tại đây.
    }

    // Vẽ nhân vật.
    @Override
    public void render(GraphicsContext gc) {

        gc.setFill(Color.ORANGE);

        gc.fillOval(
                x + 4,
                y + 4,
                GameObj.TILE_SIZE - 8,
                GameObj.TILE_SIZE - 8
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
}
