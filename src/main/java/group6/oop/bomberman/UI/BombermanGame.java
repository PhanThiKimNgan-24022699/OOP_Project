package group6.oop.bomberman.UI;

import group6.oop.bomberman.component.Direction;
import group6.oop.bomberman.component.GameObj;
import group6.oop.bomberman.component.StaticObj;
import group6.oop.bomberman.model.Bomb;
import group6.oop.bomberman.model.Player;
import group6.oop.bomberman.model.Portal;
import group6.oop.bomberman.module.map.Map;
import group6.oop.bomberman.util.HighScoreManager;
import group6.oop.bomberman.util.SoundManager;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.HashSet;
import java.util.Set;

public class BombermanGame extends Application {

    private Map map;
    private Player player;
    private int currentLevel = 1;
    private Stage stage;
    private AnimationTimer gameLoop;
    private boolean paused = false;
    private static final int MAX_LEVEL = 3;

    private final Set<KeyCode> pressedKeys = new HashSet<>();

    private KeyCode heldMovementKey = null;

    private static final int HUD_HEIGHT = 36;

    private long nextMoveTime = 0;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Bomberman");
        stage.setFullScreenExitHint("");
        showMenu();
        stage.show();
    }

    private void showMenu() {
        Label title = new Label("BOMBERMAN");
        title.setFont(Font.font("Arial", 48));
        title.setTextFill(Color.WHITE);

        Label chonMan = new Label("Chọn màn");
        chonMan.setFont(Font.font("Arial", 20));
        chonMan.setTextFill(Color.LIGHTGRAY);

        HBox levelButtons = new HBox(15);
        levelButtons.setAlignment(Pos.CENTER);
        for (int i = 1; i <= MAX_LEVEL; i++) {
            int level = i;
            Button b = new Button("Màn " + i);
            b.setFont(Font.font("Arial", 18));
            b.setPrefWidth(100);
            b.setOnAction(e -> startGame(level));
            levelButtons.getChildren().add(b);
        }

        VBox menu = new VBox(30, title, chonMan, levelButtons);
        menu.setAlignment(Pos.CENTER);
        menu.setStyle("-fx-background-color: #232323;");

        stage.setScene(new Scene(menu));
        stage.setFullScreen(true);
    }

    private void startGame(int level) {
        if (gameLoop != null) {
            gameLoop.stop();
        }
        SoundManager.getInstance().playMusic();
        currentLevel = level;
        paused = false;
        map = new Map();
        startLevel(currentLevel);

        Rectangle2D screen = Screen.getPrimary().getBounds();
        Canvas canvas = new Canvas(screen.getWidth(), screen.getHeight() - 40);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        Button pauseButton = new Button("Pause");
        pauseButton.setFocusTraversable(false);
        pauseButton.setOnAction(e -> {
            paused = !paused;
            if (paused) {
                pauseButton.setText("Resume");
                SoundManager.getInstance().pauseMusic();
            } else {
                pauseButton.setText("Pause");
                SoundManager.getInstance().playMusic();
            }
        });

        Button menuButton = new Button("Menu");
        menuButton.setFocusTraversable(false);
        menuButton.setOnAction(e -> {
            gameLoop.stop();
            SoundManager.getInstance().stopMusic();
            showMenu();
        });

        HBox topBar = new HBox(10, pauseButton, menuButton);
        topBar.setPadding(new Insets(5));
        topBar.setStyle("-fx-background-color: #232323;");

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(canvas);

        Scene scene = new Scene(root);
        setupPlayerControls(scene);
        stage.setScene(scene);
        stage.setFullScreen(true);
        root.requestFocus();

        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!paused) {
                    updateHeldMovement();
                    map.update();
                    checkLevelComplete();
                    HighScoreManager.updateHighScore(map.getScore());
                }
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
        map.setPlayer(player);
    }

    private void checkLevelComplete() {
        StaticObj tile = map.getTile(player.getCol(), player.getRow());
        if (tile instanceof Portal && map.isPortalOpen()) {
            currentLevel++;
            SoundManager.getInstance().playLevelUp();
            if (currentLevel > MAX_LEVEL) {
                System.out.println("Thang game!");
            } else {
                startLevel(currentLevel);
            }
        }
    }

    private void renderGame(GraphicsContext gc) {
        double canvasW = gc.getCanvas().getWidth();
        double canvasH = gc.getCanvas().getHeight();
        gc.setFill(Color.rgb(35, 35, 35));
        gc.fillRect(0, 0, canvasW, canvasH);

        double gameW = map.getWidth();
        double gameH = map.getHeight() + HUD_HEIGHT;
        double scale = Math.min(canvasW / gameW, canvasH / gameH);
        double offsetX = (canvasW - gameW * scale) / 2;
        double offsetY = (canvasH - gameH * scale) / 2;

        gc.save();
        gc.translate(offsetX, offsetY);
        gc.scale(scale, scale);
        gc.setFill(Color.rgb(35, 35, 35));

        gc.fillRect(
                0,
                0,
                map.getWidth(),
                HUD_HEIGHT
        );

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 14));
        double w = map.getWidth();

        gc.fillText(
                "SCORE: " + map.getScore(),
                w * 0.02,
                24
        );

        gc.fillText(
                "HIGH SCORE: " + HighScoreManager.getHighScore(),
                w * 0.20,
                24
        );

        gc.fillText(
                "HP: " + player.getHealth() + "/3",
                w * 0.48,
                24
        );
        gc.fillText(
                "ENEMY: " + map.countEnemies(),
                w * 0.62,
                24
        );
        gc.fillText(
                "LEVEL: " + map.getLevel(),
                w * 0.80,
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
        if (paused) {
            gc.setFill(Color.rgb(0, 0, 0, 0.5));
            gc.fillRect(0, HUD_HEIGHT, map.getWidth(), map.getHeight());
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Arial", 42));
            gc.fillText("PAUSED", map.getWidth() / 2.0 - 80, HUD_HEIGHT + map.getHeight() / 2.0);
        }
        gc.restore();
    }

    private void setupPlayerControls(Scene scene) {

        scene.setOnKeyPressed(event -> {

            if (player.isDead()) {
                return;
            }
            if (paused) {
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
                        System.nanoTime() + player.getMoveInterval();
            } else if (key == KeyCode.SPACE) {

                int col = player.getCol();
                int row = player.getRow();

                boolean bombExists = map.getObjects().stream()
                        .anyMatch(obj ->
                                obj instanceof Bomb
                                        && !obj.isRemoved()
                                        && obj.getCol() == col
                                        && obj.getRow() == row
                        );

                int soBom = 0;
                for (GameObj obj : map.getObjects()) {
                    if (obj instanceof Bomb && !obj.isRemoved()) {
                        soBom++;
                    }
                }
                if (!bombExists && soBom < player.getBombCount()) {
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

            nextMoveTime = currentTime + player.getMoveInterval();
        }
    }
}
