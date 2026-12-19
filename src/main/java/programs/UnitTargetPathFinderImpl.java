package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    // 8 направлений: по горизонтали, вертикали и диагонали
    private static final int[] DX = {-1, -1, -1, 0, 0, 1, 1, 1};
    private static final int[] DY = {-1, 0, 1, -1, 1, -1, 0, 1};

    /*
     * Любой шаг стоит 1, поэтому Дейкстра здесь вырождается в поиск в ширину:
     * клетки достаются из очереди в порядке возрастания расстояния и без кучи.
     */
    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();
        if (!inside(startX, startY) || !inside(targetX, targetY)) {
            return new ArrayList<>();
        }

        // препятствия - живые юниты, кроме самого атакующего и его цели
        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            if (unit != attackUnit && unit != targetUnit && unit.isAlive()
                    && inside(unit.getxCoordinate(), unit.getyCoordinate())) {
                blocked[unit.getxCoordinate()][unit.getyCoordinate()] = true;
            }
        }

        // parent[x][y] - из какой клетки мы пришли; заодно отмечает посещённые клетки
        int[][] parent = new int[WIDTH][HEIGHT];
        for (int[] column : parent) {
            Arrays.fill(column, -1);
        }

        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{startX, startY});
        parent[startX][startY] = startX * HEIGHT + startY;

        while (!queue.isEmpty()) {
            int[] cell = queue.poll();
            if (cell[0] == targetX && cell[1] == targetY) {
                return buildPath(parent, targetX, targetY, startX, startY);
            }
            for (int d = 0; d < DX.length; d++) {
                int nx = cell[0] + DX[d];
                int ny = cell[1] + DY[d];
                if (inside(nx, ny) && !blocked[nx][ny] && parent[nx][ny] == -1) {
                    parent[nx][ny] = cell[0] * HEIGHT + cell[1];
                    queue.add(new int[]{nx, ny});
                }
            }
        }
        return new ArrayList<>(); // до цели не добраться
    }

    // идём от цели назад к старту по parent, потом разворачиваем
    private List<Edge> buildPath(int[][] parent, int targetX, int targetY, int startX, int startY) {
        List<Edge> path = new ArrayList<>();
        int x = targetX;
        int y = targetY;
        while (x != startX || y != startY) {
            path.add(new Edge(x, y));
            int prev = parent[x][y];
            x = prev / HEIGHT;
            y = prev % HEIGHT;
        }
        path.add(new Edge(startX, startY));
        Collections.reverse(path);
        return path;
    }

    private boolean inside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }
}
