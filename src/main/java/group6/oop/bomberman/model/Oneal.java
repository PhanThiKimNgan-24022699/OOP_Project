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
            return super.chooseDirection();
        }

        int startCol = getCol();
        int startRow = getRow();

        int targetCol = player.getCol();
        int targetRow = player.getRow();

        if (startCol < 0 || startCol >= map.getCols()
                || startRow < 0 || startRow >= map.getRows()) {
            return null;
        }

        boolean[][] danger = createDangerMap();

        SearchData data = searchReachable(startCol, startRow, danger);

        // Ưu tiên thoát hiểm nếu Oneal đang nằm trong vùng nguy hiểm.
        if (danger[startRow][startCol]) {
            Direction escape = findEscapeDirection(data, danger, player);

            if (escape != null) {
                return escape;
            }
        }

        // Không nguy hiểm: tìm đường đến Player.
        Direction chase = findPathToPlayer(
                data,
                targetCol,
                targetRow
        );

        if (chase != null) {
            return chase;
        }

        // Không tìm được đường đến Player: tìm đường an toàn khác.
        Direction fallback = findFarthestDirection(
                data,
                danger,
                player,
                true
        );

        if (fallback != null) {
            return fallback;
        }

        // Không còn ô an toàn: chọn hướng có thể đi được.
        return findFarthestDirection(
                data,
                danger,
                player,
                false
        );
    }

    private SearchData searchReachable(
            int startCol,
            int startRow,
            boolean[][] danger) {

        int rows = map.getRows();
        int cols = map.getCols();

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

            for (int i = 0; i < 4; i++) {

                int nextCol = col + DX[i];
                int nextRow = row + DY[i];

                if (nextCol < 0 || nextCol >= cols
                        || nextRow < 0 || nextRow >= rows) {
                    continue;
                }

                if (!canMoveTo(nextCol, nextRow)) {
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
                        firstDirection[nextRow][nextCol] = DIRECTIONS[i];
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

        return new SearchData(distance, firstDirection);
    }

    private Direction findEscapeDirection(
            SearchData data,
            boolean[][] danger,
            Player player) {

        int bestCost = Integer.MAX_VALUE;
        Direction bestDirection = null;

        for (int row = 0; row < map.getRows(); row++) {
            for (int col = 0; col < map.getCols(); col++) {

                Direction direction = data.firstDirection[row][col];

                if (direction == null || danger[row][col]) {
                    continue;
                }

                if (data.distance[row][col] < bestCost) {
                    bestCost = data.distance[row][col];
                    bestDirection = direction;
                }
            }
        }

        if (bestDirection != null) {
            return bestDirection;
        }

        return findFarthestDirection(
                data,
                danger,
                player,
                false
        );
    }

    private Direction findPathToPlayer(
            SearchData data,
            int targetCol,
            int targetRow) {

        if (targetRow < 0 || targetRow >= map.getRows()
                || targetCol < 0 || targetCol >= map.getCols()) {
            return null;
        }

        return data.firstDirection[targetRow][targetCol];
    }

    private Direction findFarthestDirection(
            SearchData data,
            boolean[][] danger,
            Player player,
            boolean safeOnly) {

        int bestPlayerDistance = Integer.MIN_VALUE;
        int bestCost = Integer.MAX_VALUE;

        Direction bestDirection = null;

        for (int row = 0; row < map.getRows(); row++) {
            for (int col = 0; col < map.getCols(); col++) {

                Direction direction = data.firstDirection[row][col];

                if (direction == null) {
                    continue;
                }

                if (safeOnly && danger[row][col]) {
                    continue;
                }

                int playerDistance =
                        Math.abs(col - player.getCol())
                                + Math.abs(row - player.getRow());

                int cost = data.distance[row][col];

                if (playerDistance > bestPlayerDistance
                        || (playerDistance == bestPlayerDistance
                        && cost < bestCost)) {

                    bestPlayerDistance = playerDistance;
                    bestCost = cost;
                    bestDirection = direction;
                }
            }
        }

        return bestDirection;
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

    private void markDanger(
            boolean[][] danger,
            int col,
            int row) {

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

    private static class SearchData {

        private final int[][] distance;
        private final Direction[][] firstDirection;

        private SearchData(
                int[][] distance,
                Direction[][] firstDirection) {

            this.distance = distance;
            this.firstDirection = firstDirection;
        }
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
