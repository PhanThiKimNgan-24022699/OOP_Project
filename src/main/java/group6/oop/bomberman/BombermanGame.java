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
    private int currentLevel = 1;
    private static final int MAX_LEVEL = 3;

    private final Set<KeyCode> pressedKeys = new HashSet<>();

    private KeyCode heldMovementKey = null;

    private static final int HUD_HEIGHT = 36;

    private static final long MOVE_INTERVAL = 180_000_000L;

    private long nextMoveTime = 0;

    @Override
    public void start(Stage stage) {

        map = new Map();
        startLevel(currentLevel);


        map.setPlayer(player);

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

        AnimationTimer gameLoop = new AnimationTimer() {

            @Override
            public void handle(long now) {

                updateHeldMovement();

                map.update();
                checkLevelComplete();

                HighScoreManager.updateHighScore(map.getScore());

                renderGame(gc);
            }
        };

        gameLoop.start();
    }
    private void startLevel(int level) {
        map.loadMap("/levels/level" + level + ".txt");
        player = new Player(map.getPlayerCol(), map.getPlayerRow());
        map.addObject(player);
        player.setWorld(map.getObjects(), map.getWidth(), map.getHeight());
        player.setMap(map);
    }
    private void checkLevelComplete() {
        StaticObj tile = map.getTile(player.getCol(), player.getRow());
        if (tile instanceof Portal && map.isPortalOpen()) {
            currentLevel++;
            if (currentLevel > MAX_LEVEL) {
                System.out.println("Thang game!");
            } else {
                startLevel(currentLevel);
            }
        }
    }

    private void renderGame(GraphicsContext gc) {

        gc.setFill(Color.rgb(35, 35, 35));

        gc.fillRect(
                0,
                0,
                map.getWidth(),
                HUD_HEIGHT
        );

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 16));

        gc.fillText(
                "SCORE: " + map.getScore(),
                12,
                24
        );

        gc.fillText(
                "HIGH SCORE: " + HighScoreManager.getHighScore(),
                180,
                24
        );

        gc.fillText(
                "HP: " + player.getHealth() + "/3",
                440,
                24
        );

        gc.fillText(
                "LEVEL: " + map.getLevel(),
                map.getWidth() - 100,
                24
        );

        gc.save();

        gc.translate(0, HUD_HEIGHT);

        map.render(gc);

        gc.restore();

        if (player.isDead()) {

            gc.setFill(Color.rgb(0, 0, 0, 0.7));

            gc.fillRect(
                    0,
                    HUD_HEIGHT,
                    map.getWidth(),
                    map.getHeight()
            );

            gc.setFill(Color.RED);
            gc.setFont(Font.font("Arial", 42));

            gc.fillText(
                    "GAME OVER",
                    map.getWidth() / 2.0 - 130,
                    HUD_HEIGHT + map.getHeight() / 2.0
            );
        }
    }

    private void setupPlayerControls(Scene scene) {

        scene.setOnKeyPressed(event -> {

            if (player.isDead()) {
                return;
            }

            KeyCode key = event.getCode();

            if (!pressedKeys.add(key)) {
                return;
            }

            if (isMovementKey(key)) {

                heldMovementKey = key;

                movePlayerByKey(key);

                nextMoveTime =
                        System.nanoTime() + MOVE_INTERVAL;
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

        scene.setOnKeyReleased(event -> {

            KeyCode key = event.getCode();

            pressedKeys.remove(key);

            if (key == heldMovementKey) {
                heldMovementKey = null;
            }
        });
    }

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

    private void updateHeldMovement() {

        if (player.isDead()) {
            heldMovementKey = null;
            return;
        }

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
