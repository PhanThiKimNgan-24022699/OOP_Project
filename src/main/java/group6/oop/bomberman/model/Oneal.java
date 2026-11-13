package group6.oop.bomberman.model;

import group6.oop.bomberman.component.Direction;
import group6.oop.bomberman.component.GameObj;
import group6.oop.bomberman.component.StaticObj;
import group6.oop.bomberman.module.map.Map;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Queue;

public class Oneal extends Enemy {

    private static final long MOVE_INTERVAL = 550_000_000L;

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
    public void update() {

        if (removed) {
            return;
        }

        Player player = map.getPlayer();

        if (player == null || player.isDead()) {
            return;
        }

        long now = System.nanoTime();

        if (now >= nextMoveTime) {

            chasePlayer(player);

            nextMoveTime = now + moveInterval;
        }
    }

    private void chasePlayer(Player player) {

        int startCol = getCol();
        int startRow = getRow();

        int targetCol = player.getCol();
        int targetRow = player.getRow();

        if (startCol == targetCol && startRow == targetRow) {
            return;
        }

        int rows = map.getRows();
        int cols = map.getCols();

        boolean[][] visited = new boolean[rows][cols];

        Direction[][] firstDirection = new Direction[rows][cols];

        Queue<int[]> queue = new ArrayDeque<>();

        queue.add(new int[]{startCol, startRow});

        visited[startRow][startCol] = true;

        while (!queue.isEmpty()) {

            int[] current = queue.poll();

            int col = current[0];
            int row = current[1];

            if (col == targetCol && row == targetRow) {

                Direction direction =
                        firstDirection[row][col];

                if (direction != null) {
                    moveOneStep(direction);
                }

                return;
            }

            for (int i = 0; i < 4; i++) {

                int nextCol = col + DX[i];
                int nextRow = row + DY[i];

                if (nextCol < 0 || nextCol >= cols
                        || nextRow < 0 || nextRow >= rows) {
                    continue;
                }

                if (visited[nextRow][nextCol]) {
                    continue;
                }

                boolean isPlayerCell = nextCol == targetCol && nextRow == targetRow;

                if (!isPlayerCell && !canMoveTo(nextCol, nextRow)) {
                    continue;
                }

                visited[nextRow][nextCol] = true;

                if (col == startCol && row == startRow) {

                    firstDirection[nextRow][nextCol] =
                            DIRECTIONS[i];

                } else {

                    firstDirection[nextRow][nextCol] =
                            firstDirection[row][col];
                }

                queue.add(new int[]{nextCol, nextRow});
            }
        }

    }

    private void moveOneStep(Direction direction) {

        int nextCol = getCol() + direction.getDx();
        int nextRow = getRow() + direction.getDy();

        if (canMoveTo(nextCol, nextRow)) {

            x = nextCol * TILE_SIZE;
            y = nextRow * TILE_SIZE;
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
}
