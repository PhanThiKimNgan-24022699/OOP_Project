package group6.oop.bomberman;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.HashSet;
import java.util.Set;

public class BombermanGame extends Application {

    private Map map;
    private Player player;

    private final Set<KeyCode> pressedKeys = new HashSet<>();

    private KeyCode heldMovementKey = null;

    private static final int HUD_HEIGHT = 36;

    // Khoảng thời gian giữa hai lần di chuyển
    private static final long MOVE_INTERVAL = 180_000_000L;

    // Thời điểm được phép di chuyển ô tiếp theo
    private long nextMoveTime = 0;

    @Override
    public void start(Stage stage) {

        map = new Map();
        map.loadMap("/levels/level1.txt");

        // Tạo Player tại vị trí ký tự 'p'
        player = new Player(
                map.getPlayerCol(),
                map.getPlayerRow()
        );

        map.addObject(player);

        player.setWorld(
                map.getObjects(),
                map.getWidth(),
                map.getHeight()
        );

        // Tạo Canvas có thêm khoảng trống dành cho HUD
        Canvas canvas = new Canvas(
                map.getWidth(),
                map.getHeight() + HUD_HEIGHT
        );

        GraphicsContext gc = canvas.getGraphicsContext2D();

        Scene scene = new Scene(new Group(canvas));

        setupPlayerControls(scene);

        stage.setTitle("Bomberman");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        scene.getRoot().requestFocus();

        // Vòng lặp game
        AnimationTimer gameLoop = new AnimationTimer() {


            @Override
            public void handle(long now) {

                updateHeldMovement();

                map.update();

                // Cập nhật High Score
                HighScoreManager.updateHighScore(map.getScore());

                renderGame(gc);
            }

        };

        gameLoop.start();
    }


    private void renderGame(GraphicsContext gc) {

        // Vẽ thanh thông tin
        gc.setFill(Color.rgb(35, 35, 35));
        gc.fillRect(
                0,
                0,
                map.getWidth(),
                HUD_HEIGHT
        );

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 18));

        // Điểm hiện tại
        gc.fillText(
                "SCORE: " + map.getScore(),
                12,
                24
        );

        // Điểm cao nhất
        gc.fillText(
                "HIGH SCORE: " + HighScoreManager.getHighScore(),
                180,
                24
        );

        // Màn chơi
        gc.fillText(
                "LEVEL: " + map.getLevel(),
                map.getWidth() - 110,
                24
        );

        // Vẽ bản đồ bên dưới thanh thông tin
        gc.save();

        gc.translate(0, HUD_HEIGHT);

        map.render(gc);

        gc.restore();
    }

    // Thiết lập điều khiển bàn phím
    private void setupPlayerControls(Scene scene) {

        scene.setOnKeyPressed(event -> {

            KeyCode key = event.getCode();

            if (!pressedKeys.add(key)) {
                return;
            }

            if (isMovementKey(key)) {

                heldMovementKey = key;

                movePlayerByKey(key);

                nextMoveTime = System.nanoTime() + MOVE_INTERVAL;
            }

            else if (key == KeyCode.SPACE) {

                int col = player.getCol();
                int row = player.getRow();

                boolean bombExists = map.getObjects().stream()
                        .anyMatch(obj ->
                                obj instanceof Bomb
                                        && !obj.isRemoved()
                                        && obj.getCol() == col
                                        && obj.getRow() == row
                        );

                if (!bombExists) {
                    map.addObject(new Bomb(col, row, map));
                }
            }
        });

        // Khi thả phím
        scene.setOnKeyReleased(event -> {

            KeyCode key = event.getCode();

            pressedKeys.remove(key);

            if (key == heldMovementKey) {
                heldMovementKey = null;
            }
        });
    }

    // Kiểm tra có phải phím di chuyển không
    private boolean isMovementKey(KeyCode key) {

        return key == KeyCode.UP
                || key == KeyCode.DOWN
                || key == KeyCode.LEFT
                || key == KeyCode.RIGHT
                || key == KeyCode.W
                || key == KeyCode.A
                || key == KeyCode.S
                || key == KeyCode.D;
    }

    private void movePlayerByKey(KeyCode key) {

        switch (key) {

            case UP:
            case W:
                player.moveOneTile(Direction.UP);
                break;

            case DOWN:
            case S:
                player.moveOneTile(Direction.DOWN);
                break;

            case LEFT:
            case A:
                player.moveOneTile(Direction.LEFT);
                break;

            case RIGHT:
            case D:
                player.moveOneTile(Direction.RIGHT);
                break;

            default:
                break;
        }
    }

    // Xử lý khi người chơi giữ phím di chuyển
    private void updateHeldMovement() {

        if (heldMovementKey == null) {
            return;
        }

        long currentTime = System.nanoTime();

        if (currentTime >= nextMoveTime) {

            movePlayerByKey(heldMovementKey);

            nextMoveTime = currentTime + MOVE_INTERVAL;
        }
    }
}
