package group6.oop.bomberman.module.map;

import group6.oop.bomberman.component.GameObj;
import group6.oop.bomberman.component.StaticObj;
import group6.oop.bomberman.model.*;
import javafx.scene.canvas.GraphicsContext;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Scanner;

public class Map {
    private Portal portal;
    private int level, rows, cols;
    private StaticObj[][] tiles;
    private int playerCol, playerRow;
    private ArrayList<GameObj> objects = new ArrayList<>();
    private int score = 0;
    private Player player;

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
                if (ch == '#') {
                    tiles[r][c] = new Wall(c, r);
                } else if (ch == '*') {
                    tiles[r][c] = new Brick(c, r);
                } else if (ch == 'x') {
                    Brick b = new Brick(c, r);
                    portal = new Portal(c, r);
                    b.setHidden(portal);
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
                    objects.add(new Oneal(c, r, this));
                } else {
                    tiles[r][c] = new Grass(c, r);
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

            if (flame.collidesWith(player)) {
                if (flame.markHit(player)) {
                    player.takeDamage();
                }
            }

            for (GameObj target : new ArrayList<>(objects)) {
                if (!(target instanceof Enemy) || target.isRemoved()) {
                    continue;
                }

                Enemy enemy = (Enemy) target;

                if (flame.collidesWith(enemy)) {
                    if (flame.markHit(enemy)) {
                        enemy.takeDamage();
                        if (enemy.isRemoved()) {
                            score += 100;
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
        if (tiles[r][c] instanceof Brick) {
            score += 10;
            Brick b = (Brick) tiles[r][c];
            if (b.getHidden() != null) {
                tiles[r][c] = b.getHidden();
            } else {
                tiles[r][c] = new Grass(c, r);
            }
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

    public static void main(String[] args) {
        Map m = new Map();
        m.loadMap("/levels/level1.txt");
        int dem = 0;
        for (int r = 0; r < m.rows; r++) {
            for (int c = 0; c < m.cols; c++) {
                if (m.tiles[r][c] instanceof Wall) {
                    dem++;
                }
            }
        }
        System.out.println("So o tuong: " + dem);
        System.out.println("Nguoi choi o cot " + m.playerCol + ", hang " + m.playerRow);
        m.destroyBrick(3, 3);
        System.out.println("O (3,3) sau khi pha: " + m.tiles[3][3].getClass().getSimpleName());
        System.out.println("Diem: " + m.getScore());
        m.destroyBrick(6, 1);
        System.out.println("O (6,1) sau khi pha: " + m.tiles[1][6].getClass().getSimpleName());
    }

}
