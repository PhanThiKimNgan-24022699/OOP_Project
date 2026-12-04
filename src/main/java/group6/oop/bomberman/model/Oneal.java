package group6.oop.bomberman.model;

import group6.oop.bomberman.component.Direction;
import group6.oop.bomberman.component.GameObj;
import group6.oop.bomberman.component.StaticObj;
import group6.oop.bomberman.module.map.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

public class Oneal extends Enemy {

    private static final long MOVE_INTERVAL = 550_000_000L;
    private static final int DANGER_COST = 1000;

    private static final int[] DX = {0, 0, -1, 1};
    private static final int[] DY = {-1, 1, 0, 0};

    private static final Direction[] DIRECTIONS = {
            Direction.UP,
            Direction.DOWN,
            Direction.LEFT,
            Direction.RIGHT
    };

    public Oneal(int col, int row, Map map) {
        super(col, row, map, MOVE_INTERVAL);
        color = Color.PURPLE;
    }

    @Override
    protected Direction chooseDirection() {

        Player player = map.getPlayer();

        if (player == null || player.isDead()) {
            return null;
        }

        int startCol = (int) Math.round(x / TILE_SIZE);
        int startRow = (int) Math.round(y / TILE_SIZE);

        int targetCol = player.getCol();
        int targetRow = player.getRow();

        if (startCol == targetCol && startRow == targetRow) {
            return null;
        }

        int rows = map.getRows();
        int cols = map.getCols();

        boolean[][] danger = createDangerMap();

        int[][] distance = new int[rows][cols];

        Direction[][] firstDirection = new Direction[rows][cols];

        for (int[] line : distance) {
            Arrays.fill(line, Integer.MAX_VALUE);
        }

        PriorityQueue<Node> queue = new PriorityQueue<>(
                Comparator.comparingInt(node -> node.cost)
        );

        distance[startRow][startCol] = 0;

        queue.add(new Node(startCol, startRow, 0));

        while (!queue.isEmpty()) {

            Node current = queue.poll();

            int col = current.col;
            int row = current.row;

            if (current.cost != distance[row][col]) {
                continue;
            }

            if (col == targetCol && row == targetRow) {
                return firstDirection[row][col];
            }

            for (int i = 0; i < 4; i++) {

                int nextCol = col + DX[i];
                int nextRow = row + DY[i];

                if (nextCol < 0 || nextCol >= cols
                        || nextRow < 0 || nextRow >= rows) {
                    continue;
                }

                boolean isPlayerCell =
                        nextCol == targetCol && nextRow == targetRow;

                if (!isPlayerCell
                        && !canMoveTo(nextCol, nextRow)) {
                    continue;
                }

                int moveCost = 1;

                if (danger[nextRow][nextCol]) {
                    moveCost += DANGER_COST;
                }

                int newCost = current.cost + moveCost;

                if (newCost < distance[nextRow][nextCol]) {

                    distance[nextRow][nextCol] = newCost;

                    if (col == startCol && row == startRow) {
                        firstDirection[nextRow][nextCol] =
                                DIRECTIONS[i];
                    } else {
                        firstDirection[nextRow][nextCol] =
                                firstDirection[row][col];
                    }

                    queue.add(new Node(
                            nextCol,
                            nextRow,
                            newCost
                    ));
                }
            }
        }

        return null;
    }

    private boolean[][] createDangerMap() {

        int rows = map.getRows();
        int cols = map.getCols();

        boolean[][] danger = new boolean[rows][cols];

        for (GameObj obj : map.getObjects()) {

            if (obj.isRemoved()) {
                continue;
            }

            int col = obj.getCol();
            int row = obj.getRow();

            if (obj instanceof Bomb) {

                markDanger(danger, col, row);

                for (int i = 0; i < 4; i++) {

                    int nextCol = col + DX[i];
                    int nextRow = row + DY[i];

                    if (nextCol < 0 || nextCol >= cols
                            || nextRow < 0 || nextRow >= rows) {
                        continue;
                    }

                    StaticObj tile = map.getTile(nextCol, nextRow);

                    if (tile instanceof Wall) {
                        continue;
                    }

                    markDanger(danger, nextCol, nextRow);
                }
            }

            if (obj instanceof Flame) {
                markDanger(danger, col, row);
            }
        }

        return danger;
    }

    private void markDanger(boolean[][] danger, int col, int row) {

        if (row >= 0 && row < danger.length
                && col >= 0 && col < danger[0].length) {

            danger[row][col] = true;
        }
    }

    @Override
    public void render(GraphicsContext gc) {

        gc.setFill(Color.PURPLE);

        gc.fillOval(
                x + 3,
                y + 3,
                TILE_SIZE - 6,
                TILE_SIZE - 6
        );

        gc.setFill(Color.WHITE);

        gc.fillOval(x + 8, y + 9, 6, 6);
        gc.fillOval(x + 19, y + 9, 6, 6);

        gc.setFill(Color.BLACK);

        gc.fillOval(x + 10, y + 11, 3, 3);
        gc.fillOval(x + 21, y + 11, 3, 3);
    }

    private static class Node {

        private final int col;
        private final int row;
        private final int cost;

        private Node(int col, int row, int cost) {
            this.col = col;
            this.row = row;
            this.cost = cost;
        }
    }
}
