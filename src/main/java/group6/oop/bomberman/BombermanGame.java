
package group6.oop.bomberman;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

public class BombermanGame extends Application {

    private Map map;
    private Player player;

    @Override
    public void start(Stage stage) {

        map = new Map();
        map.loadMap("/levels/level1.txt");

        // Tạo Player tại vị trí ký tự 'p' trong file bản đồ.
        player = new Player(
                map.getPlayerCol(),
                map.getPlayerRow()
        );

        // Thêm Player vào danh sách đối tượng của Map.
        map.addObject(player);

        // Cung cấp danh sách đối tượng và kích thước bản đồ cho Player.
        player.setWorld(
                map.getObjects(),
                map.getWidth(),
                map.getHeight()
        );

        Canvas canvas = new Canvas(
                map.getWidth(),
                map.getHeight()
        );

        GraphicsContext gc = canvas.getGraphicsContext2D();

        Scene scene = new Scene(new Group(canvas));

        // Kết nối bàn phím với nhân vật.
        setupPlayerControls(scene);

        stage.setTitle("Bomberman");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        scene.getRoot().requestFocus();

        // Vòng lặp game.
        AnimationTimer gameLoop = new AnimationTimer() {

            @Override
            public void handle(long now) {
                map.update();
                map.render(gc);
            }
        };

        gameLoop.start();
    }

    private void setupPlayerControls(Scene scene) {

        scene.setOnKeyPressed(event -> {

            KeyCode key = event.getCode();

            switch (key) {

                case UP:
                case W:
                    player.setMoving(Direction.UP, true);
                    break;

                case DOWN:
                case S:
                    player.setMoving(Direction.DOWN, true);
                    break;

                case LEFT:
                case A:
                    player.setMoving(Direction.LEFT, true);
                    break;

                case RIGHT:
                case D:
                    player.setMoving(Direction.RIGHT, true);
                    break;

                case SPACE:

                    // Đặt bom tại ô hiện tại của player
                    int col = player.getCol();
                    int row = player.getRow();

                    // Kiểm tra xem ô này đã có bom chưa
                    boolean bombExists = map.getObjects().stream()
                            .anyMatch(obj ->
                                    obj instanceof Bomb
                                            && !obj.isRemoved()
                                            && obj.getCol() == col
                                            && obj.getRow() == row
                            );

                    // Chỉ đặt bom nếu ô đó chưa có bom
                    if (!bombExists) {
                        map.addObject(new Bomb(col, row, map));
                    }

                    break;

                default:
                    break;
            }
        });

        scene.setOnKeyReleased(event -> {

            KeyCode key = event.getCode();

            switch (key) {

                case UP:
                case W:
                    player.setMoving(Direction.UP, false);
                    break;

                case DOWN:
                case S:
                    player.setMoving(Direction.DOWN, false);
                    break;

                case LEFT:
                case A:
                    player.setMoving(Direction.LEFT, false);
                    break;

                case RIGHT:
                case D:
                    player.setMoving(Direction.RIGHT, false);
                    break;

                default:
                    break;
            }
        });
    }
}
