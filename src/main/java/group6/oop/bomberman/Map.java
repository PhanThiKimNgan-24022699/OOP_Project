package group6.oop.bomberman;

import javafx.scene.canvas.GraphicsContext;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Scanner;

public class Map {

    private int level, rows, cols;

    private StaticObj[][] tiles;

    private int playerCol, playerRow;

    private ArrayList<GameObj> objects = new ArrayList<>();

    private int score = 0;

    private Player player;

    public void loadMap(String path) {

        objects.clear();
        score = 0;
        player = null;

        InputStream file = Map.class.getResourceAsStream(path);

        if (file == null) {
            throw new RuntimeException(
                    "Không tìm thấy file bản đồ: " + path
            );
        }

        Scanner sc = new Scanner(file);

        level = sc.nextInt();
        rows = sc.nextInt();
        cols = sc.nextInt();
        sc.nextLine();

        System.out.println(
                "Man: " + level
                        + ", so hang: " + rows
                        + ", so cot: " + cols
        );

        tiles = new StaticObj[rows][cols];

        for (int r = 0; r < rows; r++) {

            String line = sc.hasNextLine()
                    ? sc.nextLine()
                    : "";

            for (int c = 0; c < cols; c++) {

                char ch = c < line.length()
                        ? line.charAt(c)
                        : '#';

                if (ch == '#') {

                    tiles[r][c] = new Wall(c, r);

                } else if (ch == '*') {

                    tiles[r][c] = new Brick(c, r);

                } else if (ch == 'x') {

                    Brick b = new Brick(c, r);
                    b.setHidden(new Portal(c, r));
                    tiles[r][c] = b;

                } else if (ch == 's') {

                    Brick b = new Brick(c, r);
                    b.setHidden(new SpeedItem(c, r));
                    tiles[r][c] = b;

                } else if (ch == 'f') {

                    Brick b = new Brick(c, r);
                    b.setHidden(new FlameItem(c, r));
                    tiles[r][c] = b;

                } else if (ch == 'b') {

                    Brick b = new Brick(c, r);
                    b.setHidden(new BombItem(c, r));
                    tiles[r][c] = b;

                } else if (ch == 'p') {

                    playerCol = c;
                    playerRow = r;

                    tiles[r][c] = new Grass(c, r);

                } else if (ch == '1') {

                    tiles[r][c] = new Grass(c, r);

                    objects.add(new Balloom(c, r, this));

                } else if (ch == '2') {

                    tiles[r][c] = new Grass(c, r);

                    objects.add(new Bot(c, r, this));

                } else {

                    tiles[r][c] = new Grass(c, r);
                }

                objects.add(tiles[r][c]);

                if (ch == '1') {
                    objects.add(new Balloom(c, r, this));
                } else if (ch == '2') {
                    objects.add(new Bot(c, r, this));
                }
            }
        }

        sc.close();
    }

    public int getWidth() {
        return cols * GameObj.TILE_SIZE;
    }

    public int getHeight() {
        return rows * GameObj.TILE_SIZE;
    }

    public void update() {

        ArrayList<GameObj> banSao = new ArrayList<>(objects);

        for (GameObj obj : banSao) {
            if (!obj.isRemoved()) {
                obj.update();
            }
        }

        handleFlameCollisions();

        for (int i = objects.size() - 1; i >= 0; i--) {

            if (objects.get(i).isRemoved()) {
                objects.remove(i);
            }
        }
    }

    // Lửa gây sát thương cho Player và Enemy
    private void handleFlameCollisions() {

        for (GameObj obj : new ArrayList<>(objects)) {

            if (!(obj instanceof Flame) || obj.isRemoved()) {
                continue;
            }

            Flame flame = (Flame) obj;

            if (player != null
                    && !player.isRemoved()
                    && !player.isDead()
                    && flame.collidesWith(player)
                    && flame.markHit(player)) {

                player.takeDamage();
            }

            for (GameObj target : new ArrayList<>(objects)) {

                if (!(target instanceof Enemy) || target.isRemoved()) {
                    continue;
                }

                Enemy enemy = (Enemy) target;

                if (flame.collidesWith(enemy)
                        && flame.markHit(enemy)) {

                    enemy.takeDamage();

                    if (enemy.isRemoved()) {
                        System.out.println(
                                enemy.getClass().getSimpleName()
                                        + " đã bị tiêu diệt!"
                        );
                    }
                }
            }
        }
    }

    public void render(GraphicsContext gc) {

        for (GameObj obj : objects) {

            if (!obj.isRemoved()) {
                obj.render(gc);
            }
        }
    }

    public boolean isBlocked(int c, int r) {

        if (r < 0 || r >= rows || c < 0 || c >= cols) {
            return true;
        }

        return !tiles[r][c].isPassable();
    }

    public boolean canMoveTo(double x, double y) {

        int size = GameObj.TILE_SIZE;

        int left = (int) (x / size);
        int right = (int) ((x + size - 1) / size);

        int top = (int) (y / size);
        int bottom = (int) ((y + size - 1) / size);

        return !isBlocked(left, top)
                && !isBlocked(right, top)
                && !isBlocked(left, bottom)
                && !isBlocked(right, bottom);
    }

    // Phá gạch
    public void destroyBrick(int c, int r) {

        if (r < 0 || r >= rows || c < 0 || c >= cols) {
            return;
        }

        if (!(tiles[r][c] instanceof Brick)) {
            return;
        }

        Brick brick = (Brick) tiles[r][c];

        score += 10;

        StaticObj replacement;

        if (brick.getHidden() != null) {
            replacement = brick.getHidden();
        } else {
            replacement = new Grass(c, r);
        }

        tiles[r][c] = replacement;

        int index = objects.indexOf(brick);

        if (index >= 0) {
            objects.set(index, replacement);
        } else {
            objects.add(replacement);
        }
    }

    public int getPlayerCol() {
        return playerCol;
    }

    public int getPlayerRow() {
        return playerRow;
    }

    public void addObject(GameObj obj) {
        if (obj != null && !objects.contains(obj)) {
            objects.add(obj);
        }
    }

    public ArrayList<GameObj> getObjects() {
        return objects;
    }

    public StaticObj getTile(int c, int r) {

        if (r < 0 || r >= rows || c < 0 || c >= cols) {
            return null;
        }

        return tiles[r][c];
    }

    public int getScore() {
        return score;
    }

    public int getLevel() {
        return level;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }
}
