package group6.oop.bomberman.module.map;

import group6.oop.bomberman.component.GameObj;
import group6.oop.bomberman.component.StaticObj;
import group6.oop.bomberman.model.*;
import group6.oop.bomberman.util.SoundManager;
import javafx.scene.canvas.GraphicsContext;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Scanner;

public class Map {
    private Portal portal;
    private ThemeFactory theme = new GrassTheme();
    private int level, rows, cols;
    private StaticObj[][] tiles;
    private int playerCol, playerRow;
    private ArrayList<GameObj> objects = new ArrayList<>();
    private int score = 0;
    private Player player;

    private ThemeFactory chooseTheme(int level) {
        if (level == 2) {
            return new DesertTheme();
        }
        if (level == 3) {
            return new SnowTheme();
        }
        return new GrassTheme();
    }

    public int countEnemies() {
        int dem = 0;
        for (GameObj obj : objects) {
            if (obj instanceof Enemy && !obj.isRemoved()) {
                dem++;
            }
        }
        return dem;
    }

    public boolean isPortalOpen() {
        return countEnemies() == 0;
    }

    public void loadMap(String path) {
        objects.clear();
        portal = null;
        InputStream file = Map.class.getResourceAsStream(path);
        if (file == null) {
            System.out.println("Khong tim thay file ban do: " + path);
            return;
        }
        Scanner sc = new Scanner(file);

        level = sc.nextInt();
        rows = sc.nextInt();
        cols = sc.nextInt();
        sc.nextLine();
        theme = chooseTheme(level);

        System.out.println("Man: " + level + ", so hang: " + rows + ", so cot: " + cols);
        tiles = new StaticObj[rows][cols];
        for (int r = 0; r < rows; r++) {
            String line;
            if (sc.hasNextLine()) {
                line = sc.nextLine();
            } else {
                line = "";
            }
            for (int c = 0; c < cols; c++) {
                char ch;
                if (c < line.length()) {
                    ch = line.charAt(c);
                } else {
                    ch = '#';
                }
                tiles[r][c] = EntityFactory.createTile(ch, c, r, theme);

                Enemy enemy = EntityFactory.createEnemy(ch, c, r, this);
                if (enemy != null) {
                    objects.add(enemy);
                }

                if (ch == 'p') {
                    playerCol = c;
                    playerRow = r;
                }

                if (ch == 'x') {
                    portal = (Portal) ((Brick) tiles[r][c]).getHidden();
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
        handleEnemyCollisions();
        checkItemPickup();

        for (int i = objects.size() - 1; i >= 0; i--) {
            if (objects.get(i).isRemoved()) {
                objects.remove(i);
            }
        }
        if (portal != null) {
            portal.setOpen(isPortalOpen());
        }
    }


    private void handleFlameCollisions() {

        if (player == null || player.isDead()) {
            return;
        }

        for (GameObj obj : new ArrayList<>(objects)) {

            if (!(obj instanceof Flame) || obj.isRemoved()) {
                continue;
            }

            Flame flame = (Flame) obj;

            int flameCol = flame.getCol();
            int flameRow = flame.getRow();

            if (player.getCol() == flameCol
                    && player.getRow() == flameRow) {

                if (flame.markHit(player)) {
                    player.takeDamage();
                }
            }

            for (GameObj target : new ArrayList<>(objects)) {

                if (!(target instanceof Enemy) || target.isRemoved()) {
                    continue;
                }

                Enemy enemy = (Enemy) target;

                if (enemy.getCol() == flameCol
                        && enemy.getRow() == flameRow) {

                    if (flame.markHit(enemy)) {

                        enemy.takeDamage();

                        if (enemy.isRemoved()) {
                            score += 100;
                            SoundManager.getInstance().playEnemyDie();

                            System.out.println(
                                    enemy.getClass().getSimpleName()
                                            + " đã bị tiêu diệt!"
                            );
                        }
                    }
                }
            }
        }
    }

    private void handleEnemyCollisions() {
        if (player == null || player.isDead()) {
            return;
        }
        for (GameObj obj : new ArrayList<>(objects)) {

            if (!(obj instanceof Enemy) || obj.isRemoved()) {
                continue;
            }
            Enemy enemy = (Enemy) obj;
            if (enemy.collidesWith(player)) {
                player.takeDamage();
            }
        }
    }

    private void checkItemPickup() {
        if (player == null || player.isDead()) {
            return;
        }
        int c = player.getCol();
        int r = player.getRow();
        StaticObj tile = getTile(c, r);
        if (tile instanceof Item) {
            Item item = (Item) tile;
            item.applyEffect(player);
            tiles[r][c] = EntityFactory.createTile(' ', c, r, theme);
            score += 50;
            SoundManager.getInstance().playPickup();
        }
    }

    public void render(GraphicsContext gc) {

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                tiles[r][c].render(gc);
            }
        }
        for (GameObj obj : objects) {
            obj.render(gc);
        }
    }


    public boolean isBlocked(int c, int r) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) {
            return true;
        }
        if (tiles[r][c].isPassable()) {
            return false;
        } else {
            return true;
        }
    }

    public boolean canMoveTo(double x, double y) {
        int size = GameObj.TILE_SIZE;

        int left = (int) (x / size);
        int right = (int) ((x + size - 1) / size);
        int top = (int) (y / size);
        int bottom = (int) ((y + size - 1) / size);

        if (isBlocked(left, top)) {
            return false;
        }
        if (isBlocked(right, top)) {
            return false;
        }
        if (isBlocked(left, bottom)) {
            return false;
        }
        if (isBlocked(right, bottom)) {
            return false;
        }
        return true;
    }

    public void destroyBrick(int c, int r) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) {
            return;
        }
        if (tiles[r][c] instanceof Brick) {
            score += 10;
            Brick b = (Brick) tiles[r][c];
            if (b.getHidden() != null) {
                tiles[r][c] = b.getHidden();
            } else {
                tiles[r][c] = EntityFactory.createTile(' ', c, r, theme);
            }
            SoundManager.getInstance().playBrickBreak();
        }
    }

    public int getPlayerCol() {
        return playerCol;
    }

    public int getPlayerRow() {
        return playerRow;
    }

    public void addObject(GameObj obj) {
        objects.add(obj);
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

    public void setPlayer(Player p) {
        player = p;
    }

    public Player getPlayer() {
        return player;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }
}
