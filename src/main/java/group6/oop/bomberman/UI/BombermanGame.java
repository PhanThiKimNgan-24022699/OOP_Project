package group6.oop.bomberman.UI;

import group6.oop.bomberman.component.Direction;
import group6.oop.bomberman.component.GameObj;
import group6.oop.bomberman.component.StaticObj;
import group6.oop.bomberman.model.*;
import group6.oop.bomberman.module.map.*;
import group6.oop.bomberman.util.Leaderboard;
import group6.oop.bomberman.util.ScoreEntry;
import group6.oop.bomberman.util.SoundManager;
import javafx.animation.*;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

public class BombermanGame extends Application {

    private final Leaderboard leaderboard = new Leaderboard();

    private boolean gameEnded = false;
    private boolean gameWon = false;
    private boolean paused = false;

    private int highScore = 0;
    private int currentLevel = 1;

    private Map map;
    private Player player;

    private Stage stage;
    private AnimationTimer gameLoop;

    private static final int MAX_LEVEL = 3;
    private static final int HUD_HEIGHT = 36;

    private final Set<KeyCode> pressedKeys = new LinkedHashSet<>();

    private KeyCode heldMovementKey = null;

    private long lastFrameTime = 0;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Bomberman");
        stage.setFullScreenExitHint("");
        showMenu();
        stage.show();
    }

    private void showMenu() {
        Text title = new Text("BOMBERMAN");
        title.getStyleClass().add("game-title-text");
        DropShadow whiteOutline = new DropShadow(BlurType.GAUSSIAN, Color.WHITE, 10, 1.0, 0, 0);
        DropShadow darkShadow = new DropShadow(BlurType.GAUSSIAN, Color.rgb(40, 10, 0, 0.7), 18, 0.3, 0, 10);
        darkShadow.setInput(whiteOutline);
        title.setEffect(darkShadow);


        ScaleTransition pulse = new ScaleTransition(Duration.seconds(1.2), title);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.06);
        pulse.setToY(1.06);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();

        HBox levelButtons = new HBox(24);
        levelButtons.setAlignment(Pos.CENTER);

        String[] doKho = {"Dễ", "Vừa", "Khó"};
        ThemeFactory[] themes = {new GrassTheme(), new DesertTheme(), new SnowTheme()};
        for (int i = 1; i <= MAX_LEVEL; i++) {
            int level = i;

            Label so = new Label(String.valueOf(i));
            so.getStyleClass().add("level-number");

            Label ten = new Label(i <= doKho.length ? doKho[i - 1] : "");
            ten.getStyleClass().add("level-label");

            Canvas preview = createThemePreview(themes[Math.min(i, 3) - 1]);
            StackPane hinh = new StackPane(preview, so);
            VBox noiDung = new VBox(6, hinh, ten);
            noiDung.setAlignment(Pos.CENTER);

            Button b = new Button();
            b.setGraphic(noiDung);
            b.getStyleClass().addAll("level-card", "level-" + Math.min(i, 3));
            b.setOnAction(e -> startGame(level));

            levelButtons.getChildren().add(b);
        }

        Button exitButton = new Button("THOÁT");
        exitButton.setGraphic(exitIcon());
        exitButton.setGraphicTextGap(10);
        exitButton.getStyleClass().addAll("game-button", "corner-button", "corner-exit");
        exitButton.setOnAction(e -> Platform.exit());

        Button topButton = new Button("TOP 10");
        topButton.setGraphic(trophyIcon());
        topButton.setGraphicTextGap(10);
        topButton.getStyleClass().addAll("game-button", "corner-button");
        topButton.setOnAction(e -> showLeaderboard());

        Label panelTitle = new Label("CHỌN MÀN CHƠI");
        panelTitle.getStyleClass().add("panel-title");

        VBox panel = new VBox(25, panelTitle, levelButtons);
        panel.setAlignment(Pos.CENTER);
        panel.getStyleClass().add("menu-panel");
        panel.setMaxWidth(640);

        StackPane root = showScreen(new VBox(50, title, panel));

        root.getChildren().addAll(topButton, exitButton);

        StackPane.setAlignment(topButton, Pos.TOP_RIGHT);
        StackPane.setMargin(topButton, new Insets(30));

        StackPane.setAlignment(exitButton, Pos.TOP_LEFT);
        StackPane.setMargin(exitButton, new Insets(30));

        InputStream mascotIn = getClass().getResourceAsStream("/images/mascot.png");
        if (mascotIn != null) {
            ImageView mascot = new ImageView(new Image(mascotIn));
            mascot.setFitWidth(320);
            mascot.setPreserveRatio(true);

            TranslateTransition bounce = new TranslateTransition(Duration.seconds(0.7), mascot);
            bounce.setByY(-25);
            bounce.setAutoReverse(true);
            bounce.setCycleCount(Animation.INDEFINITE);
            bounce.play();

            root.getChildren().add(mascot);
            StackPane.setAlignment(mascot, Pos.BOTTOM_LEFT);
            StackPane.setMargin(mascot, new Insets(0, 0, 180, 110));
        }
    }


    private void drawMenuBackground(GraphicsContext gc) {
        double w = gc.getCanvas().getWidth();
        double h = gc.getCanvas().getHeight();

        int t = GameObj.TILE_SIZE * 2;
        int cols = (int) (w / t) + 1;
        int rows = (int) (h / t) + 1;

        gc.save();
        gc.scale(2, 2);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                StaticObj tile;

                if (r % 2 == 0 && c % 2 == 0) {
                    tile = new Wall(c, r);
                } else if ((c * 7 + r * 13) % 5 == 0) {
                    tile = new Brick(c, r);
                } else {
                    tile = new Grass(c, r);
                }

                tile.render(gc);
            }
        }

        gc.restore();

        gc.setFill(Color.rgb(0, 0, 0, 0.15));
        gc.fillRect(0, 0, w, h);
    }

    private Canvas createThemePreview(ThemeFactory theme) {
        Canvas preview = new Canvas(128, 96);
        GraphicsContext gc = preview.getGraphicsContext2D();

        char[][] layout = {
                {'#', ' ', '*', ' '},
                {' ', '#', ' ', '#'},
                {'*', ' ', ' ', '*'}
        };

        for (int r = 0; r < layout.length; r++) {
            for (int c = 0; c < layout[r].length; c++) {
                StaticObj tile;
                if (layout[r][c] == '#') {
                    tile = theme.createWall(c, r);
                } else if (layout[r][c] == '*') {
                    tile = theme.createBrick(c, r);
                } else {
                    tile = theme.createGrass(c, r);
                }
                tile.render(gc);
            }
        }

        Rectangle clip = new Rectangle(128, 96);
        clip.setArcWidth(16);
        clip.setArcHeight(16);
        preview.setClip(clip);
        return preview;
    }

    private void startGame(int level) {
        if (gameLoop != null) {
            gameLoop.stop();
        }

        SoundManager.getInstance().playMusic();

        currentLevel = level;
        paused = false;
        gameEnded = false;
        gameWon = false;

        highScore = leaderboard.getTopScore();

        pressedKeys.clear();
        heldMovementKey = null;
        lastFrameTime = 0;

        map = new Map();
        startLevel(currentLevel);

        Rectangle2D screen = Screen.getPrimary().getBounds();

        Canvas canvas = new Canvas(
                screen.getWidth(),
                screen.getHeight() - 60
        );

        GraphicsContext gc = canvas.getGraphicsContext2D();

        Button pauseButton = new Button("Pause");
        pauseButton.setFocusTraversable(false);

        pauseButton.setOnAction(e -> {
            if (gameEnded) {
                return;
            }

            paused = !paused;

            if (paused) {
                pauseButton.setText("Resume");
                SoundManager.getInstance().pauseMusic();
            } else {
                pauseButton.setText("Pause");
                SoundManager.getInstance().playMusic();
                lastFrameTime = 0;
            }
        });

        Button menuButton = new Button("Menu");
        menuButton.setFocusTraversable(false);

        menuButton.setOnAction(e -> {
            if (gameLoop != null) {
                gameLoop.stop();
            }

            SoundManager.getInstance().stopMusic();
            pressedKeys.clear();
            heldMovementKey = null;

            showMenu();
        });

        pauseButton.getStyleClass().addAll("game-button", "small-button");
        menuButton.getStyleClass().addAll("game-button", "small-button");

        HBox topBar = new HBox(10, pauseButton, menuButton);
        topBar.getStyleClass().add("top-bar");

        BorderPane root = new BorderPane();
        root.getStyleClass().add("menu-root");
        root.setTop(topBar);
        root.setCenter(canvas);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(
                getClass().getResource("/style.css").toExternalForm()
        );

        setupPlayerControls(scene);

        stage.setScene(scene);
        stage.setFullScreen(true);

        root.requestFocus();

        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double deltaTime;

                if (lastFrameTime == 0) {
                    deltaTime = 0;
                } else {
                    deltaTime = (now - lastFrameTime) / 1_000_000_000.0;
                }

                lastFrameTime = now;
                deltaTime = Math.min(deltaTime, 0.05);

                if (!paused && !gameEnded) {
                    updateHeldMovement(deltaTime);

                    map.update();

                    checkLevelComplete();
                }

                if (!gameEnded && player.isDead()) {
                    endGame(false);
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

        player.setWorld(
                map.getObjects(),
                map.getWidth(),
                map.getHeight()
        );

        player.setMap(map);
        map.setPlayer(player);

        pressedKeys.clear();
        heldMovementKey = null;
    }

    private void checkLevelComplete() {
        if (player == null || player.isDead() || gameEnded) {
            return;
        }

        StaticObj tile = map.getTile(
                player.getCol(),
                player.getRow()
        );

        if (tile instanceof Portal && map.isPortalOpen()) {
            currentLevel++;

            SoundManager.getInstance().playLevelUp();

            if (currentLevel > MAX_LEVEL) {
                endGame(true);
            } else {
                startLevel(currentLevel);
            }
        }
    }

    private void renderGame(GraphicsContext gc) {
        double canvasW = gc.getCanvas().getWidth();
        double canvasH = gc.getCanvas().getHeight();

        gc.clearRect(0, 0, canvasW, canvasH);

        double gameW = map.getWidth();
        double gameH = map.getHeight() + HUD_HEIGHT;

        double scale = Math.min(
                canvasW / gameW,
                canvasH / gameH
        );

        double offsetX = (canvasW - gameW * scale) / 2;
        double offsetY = (canvasH - gameH * scale) / 2;

        gc.save();

        gc.translate(offsetX, offsetY);
        gc.scale(scale, scale);

        double w = map.getWidth();

// Nền thanh điểm: gradient tím đậm -> xanh đen, kèm đường viền cam bên dưới
        LinearGradient bg = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#2b2d6e")), new Stop(1, Color.web("#0d0e24")));
        gc.setFill(bg);
        gc.fillRect(0, 0, w, HUD_HEIGHT);
        gc.setFill(Color.web("#ff9a2e"));
        gc.fillRect(0, HUD_HEIGHT - 3, w, 3);

        gc.setFont(Font.font("Arial Black", 12));

        gc.setFill(Color.web("#ffe2c4"));
        gc.fillText("SCORE: " + map.getScore(), w * 0.02, 23);

        gc.setFill(Color.web("#ffd34d"));
        gc.fillText("HIGH SCORE: " + Math.max(highScore, map.getScore()), w * 0.20, 23);

// 3 trái tim: đầy = còn máu, xám = đã mất
        for (int i = 0; i < 3; i++) {
            drawHeart(gc, w * 0.48 + i * 22, 10, 16, i < player.getHealth());
        }

        gc.setFill(Color.web("#ff8fa8"));
        gc.fillText("ENEMY: " + map.countEnemies(), w * 0.62, 23);

        gc.setFill(Color.web("#7be36b"));
        gc.fillText("LEVEL: " + map.getLevel(), w * 0.80, 23);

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

            gc.setFill(Color.web("#ff4444"));
            gc.setFont(Font.font("Arial Black", 40));
            gc.setTextAlign(TextAlignment.CENTER);

            gc.fillText(
                    "GAME OVER",
                    map.getWidth() / 2.0,
                    HUD_HEIGHT + map.getHeight() / 2.0
            );

            gc.setTextAlign(TextAlignment.LEFT);
        }

        if (gameWon) {
            gc.setFill(Color.rgb(0, 0, 0, 0.6));
            gc.fillRect(
                    0,
                    HUD_HEIGHT,
                    map.getWidth(),
                    map.getHeight()
            );

            gc.setFill(Color.web("#7be36b"));
            gc.setFont(Font.font("Arial Black", 40));
            gc.setTextAlign(TextAlignment.CENTER);

            gc.fillText(
                    "YOU WIN!",
                    map.getWidth() / 2.0,
                    HUD_HEIGHT + map.getHeight() / 2.0
            );

            gc.setTextAlign(TextAlignment.LEFT);
        }

        if (paused) {
            gc.setFill(Color.rgb(0, 0, 0, 0.5));
            gc.fillRect(
                    0,
                    HUD_HEIGHT,
                    map.getWidth(),
                    map.getHeight()
            );

            gc.setFill(Color.web("#ffe2c4"));
            gc.setFont(Font.font("Arial Black", 40));
            gc.setTextAlign(TextAlignment.CENTER);

            gc.fillText(
                    "PAUSED",
                    map.getWidth() / 2.0,
                    HUD_HEIGHT + map.getHeight() / 2.0
            );

            gc.setTextAlign(TextAlignment.LEFT);
        }

        gc.restore();
    }

    private void setupPlayerControls(Scene scene) {
        scene.setOnKeyPressed(event -> {
            if (player == null || player.isDead() || paused || gameEnded) {
                return;
            }

            KeyCode key = event.getCode();

            if (isMovementKey(key)) {
                pressedKeys.remove(key);
                pressedKeys.add(key);
                heldMovementKey = key;
                return;
            }

            if (key == KeyCode.SPACE) {
                if (!pressedKeys.add(key)) {
                    return;
                }

                int col = player.getCol();
                int row = player.getRow();

                boolean bombExists = map.getObjects().stream()
                        .anyMatch(obj ->
                                obj instanceof Bomb
                                        && !obj.isRemoved()
                                        && obj.getCol() == col
                                        && obj.getRow() == row
                        );

                int bombCount = 0;

                for (GameObj obj : map.getObjects()) {
                    if (obj instanceof Bomb && !obj.isRemoved()) {
                        bombCount++;
                    }
                }

                if (!bombExists && bombCount < player.getBombCount()) {
                    map.addObject(new Bomb(col, row, map));
                }
            }
        });

        scene.setOnKeyReleased(event -> {
            KeyCode key = event.getCode();

            pressedKeys.remove(key);

            if (key == heldMovementKey) {
                heldMovementKey = null;

                for (KeyCode pressedKey : pressedKeys) {
                    if (isMovementKey(pressedKey)) {
                        heldMovementKey = pressedKey;
                    }
                }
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

    private Direction getDirectionFromKey(KeyCode key) {
        switch (key) {
            case UP:
            case W:
                return Direction.UP;

            case DOWN:
            case S:
                return Direction.DOWN;

            case LEFT:
            case A:
                return Direction.LEFT;

            case RIGHT:
            case D:
                return Direction.RIGHT;

            default:
                return null;
        }
    }

    private void updateHeldMovement(double deltaTime) {
        if (player == null || player.isDead() || heldMovementKey == null) {
            return;
        }

        Direction direction = getDirectionFromKey(heldMovementKey);

        if (direction != null) {
            player.moveContinuous(direction, deltaTime);
        }
    }

    private void endGame(boolean won) {
        if (gameEnded) {
            return;
        }

        gameEnded = true;
        gameWon = won;

        pressedKeys.clear();
        heldMovementKey = null;

        int score = map.getScore();
        int level = Math.min(currentLevel, MAX_LEVEL);

        SoundManager.getInstance().stopMusic();

        PauseTransition wait = new PauseTransition(Duration.seconds(2));

        wait.setOnFinished(e -> {
            if (gameLoop != null) {
                gameLoop.stop();
            }

            showEndScreen(won, score, level);
        });

        wait.play();
    }

    private StackPane showScreen(VBox content) {
        Rectangle2D screen = Screen.getPrimary().getBounds();

        Node bg;
        InputStream in = getClass().getResourceAsStream("/images/menu_bg.png");
        if (in != null) {
            ImageView view = new ImageView(new Image(in));
            view.setFitWidth(screen.getWidth());
            view.setFitHeight(screen.getHeight());
            bg = view;
        } else {
            Canvas canvas = new Canvas(screen.getWidth(), screen.getHeight());
            drawMenuBackground(canvas.getGraphicsContext2D());
            bg = canvas;
        }

        content.setAlignment(Pos.CENTER);

        StackPane root = new StackPane(bg, content);
        root.getStyleClass().add("menu-root");

        Scene scene = new Scene(root);

        scene.getStylesheets().add(
                getClass().getResource("/style.css").toExternalForm()
        );

        stage.setScene(scene);
        stage.setFullScreen(true);

        return root;
    }

    private void showEndScreen(boolean won, int score, int level) {
        Label title = new Label(won ? "YOU WIN!" : "GAME OVER");
        title.getStyleClass().add("game-title");

        Label scoreLabel = new Label("Điểm của bạn: " + score);
        scoreLabel.getStyleClass().add("panel-title");

        TextField nameField = new TextField();
        nameField.setPromptText("Nhập tên của bạn");
        nameField.getStyleClass().add("name-input");
        nameField.setMaxWidth(320);

        Button saveButton = new Button("LƯU ĐIỂM");
        saveButton.getStyleClass().addAll("game-button", "vn-button");

        saveButton.setOnAction(e -> {
            String name = nameField.getText();

            if (name.length() > 12) {
                name = name.substring(0, 12);
            }

            leaderboard.addScore(name, score, level);
            showLeaderboard();
        });

        nameField.setOnAction(e -> saveButton.fire());

        Button menuButton = new Button("VỀ MENU");
        menuButton.getStyleClass().addAll(
                "game-button",
                "vn-button",
                "exit-button"
        );

        menuButton.setOnAction(e -> showMenu());

        HBox buttons = new HBox(20, saveButton, menuButton);
        buttons.setAlignment(Pos.CENTER);

        VBox panel = new VBox(
                20,
                scoreLabel,
                nameField,
                buttons
        );

        panel.setAlignment(Pos.CENTER);
        panel.getStyleClass().add("menu-panel");
        panel.setMaxWidth(640);

        showScreen(new VBox(40, title, panel));

        nameField.requestFocus();
    }

    private void showLeaderboard() {
        Label title = new Label("TOP 10");
        title.getStyleClass().add("game-title");

        GridPane table = new GridPane();
        table.setHgap(50);
        table.setVgap(10);
        table.setAlignment(Pos.CENTER);

        String[] headers = {"Hạng", "Tên", "Điểm", "Màn"};

        for (int c = 0; c < headers.length; c++) {
            Label h = new Label(headers[c]);
            h.getStyleClass().add("table-header");
            table.add(h, c, 0);
        }

        ArrayList<ScoreEntry> list = leaderboard.getEntries();

        if (list.isEmpty()) {
            Label none = new Label("Chưa có ai chơi");
            none.getStyleClass().add("table-cell");
            table.add(none, 0, 1, 4, 1);
        }

        for (int i = 0; i < list.size(); i++) {
            ScoreEntry entry = list.get(i);

            Label[] cells = {
                    new Label(String.valueOf(i + 1)),
                    new Label(entry.getName()),
                    new Label(String.valueOf(entry.getScore())),
                    new Label(String.valueOf(entry.getLevel()))
            };

            for (int c = 0; c < cells.length; c++) {
                cells[c].getStyleClass().add("table-cell");

                if (i == 0) {
                    cells[c].getStyleClass().add("first-place");
                }

                table.add(cells[c], c, i + 1);
            }
        }

        Button backButton = new Button("VỀ MENU");
        backButton.getStyleClass().addAll("game-button", "vn-button");
        backButton.setOnAction(e -> showMenu());

        VBox panel = new VBox(25, table, backButton);
        panel.setAlignment(Pos.CENTER);
        panel.getStyleClass().add("menu-panel");
        panel.setMaxWidth(700);

        showScreen(new VBox(40, title, panel));
    }

    private Group trophyIcon() {
        Color gold = Color.web("#ffd34d");

        SVGPath cup = new SVGPath();
        cup.setContent(
                "M6 3 H18 V8 C18 11.3 15.3 14 12 14 C8.7 14 6 11.3 6 8 Z"
        );
        cup.setFill(gold);

        SVGPath handles = new SVGPath();
        handles.setContent(
                "M6 5 H3.5 C3.5 9 5 10.5 6.8 10.5 M18 5 H20.5 C20.5 9 19 10.5 17.2 10.5"
        );
        handles.setFill(Color.TRANSPARENT);
        handles.setStroke(gold);
        handles.setStrokeWidth(1.6);

        Rectangle stem = new Rectangle(11, 14, 2, 4);
        stem.setFill(gold);

        Rectangle base = new Rectangle(8, 18, 8, 3);
        base.setArcWidth(2);
        base.setArcHeight(2);
        base.setFill(Color.web("#e0a800"));

        Group icon = new Group(handles, cup, stem, base);
        icon.setScaleX(1.4);
        icon.setScaleY(1.4);

        return new Group(icon);
    }

    private Group exitIcon() {
        SVGPath arc = new SVGPath();
        arc.setContent("M7.5 6.5 A7 7 0 1 0 16.5 6.5");
        arc.setFill(Color.TRANSPARENT);
        arc.setStroke(Color.WHITE);
        arc.setStrokeWidth(2.2);
        arc.setStrokeLineCap(StrokeLineCap.ROUND);

        SVGPath line = new SVGPath();
        line.setContent("M12 3 V12");
        line.setStroke(Color.WHITE);
        line.setStrokeWidth(2.2);
        line.setStrokeLineCap(StrokeLineCap.ROUND);

        Group icon = new Group(arc, line);
        icon.setScaleX(1.2);
        icon.setScaleY(1.2);

        return new Group(icon);
    }

    // Vẽ trái tim = 2 hình tròn ở trên + 1 hình tam giác ở dưới
    private void drawHeart(GraphicsContext gc, double x, double y, double s, boolean full) {
        gc.setFill(full ? Color.web("#ff3b5c") : Color.web("#4a3a5a"));
        gc.fillOval(x, y, s * 0.55, s * 0.55);
        gc.fillOval(x + s * 0.45, y, s * 0.55, s * 0.55);
        gc.fillPolygon(
                new double[]{x + s * 0.04, x + s * 0.96, x + s * 0.5},
                new double[]{y + s * 0.35, y + s * 0.35, y + s}, 3);
    }
}

