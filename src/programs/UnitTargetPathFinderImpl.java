package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int width = 27;
        int height = 21;

        // клетки, занятые живыми юнитами. атакующий и цель исключаются из препятствий
        boolean[][] blocked = new boolean[width][height];
        for (int i = 0; i < existingUnitList.size(); i++) {
            Unit unit = existingUnitList.get(i);
            if (!unit.isAlive()) {
                continue;
            }
            if (unit == attackUnit || unit == targetUnit) {
                continue;
            }
            int x = unit.getxCoordinate();
            int y = unit.getyCoordinate();
            blocked[x][y] = true;
        }

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        boolean[][] visited = new boolean[width][height];
        int[][] prevX = new int[width][height];
        int[][] prevY = new int[width][height];

        // очередь клеток для поиска в ширину
        int[] queueX = new int[width * height];
        int[] queueY = new int[width * height];
        int head = 0;
        int tail = 0;

        queueX[tail] = startX;
        queueY[tail] = startY;
        tail++;
        visited[startX][startY] = true;
        prevX[startX][startY] = -1;

        // массивы для разных направлений
        int[] dx = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dy = {-1, 0, 1, -1, 1, -1, 0, 1};

        boolean found = false;
        while (head < tail) {
            int x = queueX[head];
            int y = queueY[head];
            head++;

            if (x == targetX && y == targetY) {
                found = true;
                break;
            }

            for (int i = 0; i < 8; i++) {
                int nextX = x + dx[i];
                int nextY = y + dy[i];

                if (nextX < 0 || nextX >= width || nextY < 0 || nextY >= height) {
                    continue;
                }
                if (visited[nextX][nextY] || blocked[nextX][nextY]) {
                    continue;
                }

                visited[nextX][nextY] = true;
                prevX[nextX][nextY] = x;
                prevY[nextX][nextY] = y;
                queueX[tail] = nextX;
                queueY[tail] = nextY;
                tail++;
            }
        }

        List<Edge> path = new ArrayList<>();
        if (!found) {
            return path;
        }

        // построение пути (от цели)
        int x = targetX;
        int y = targetY;
        while (x != -1) {
            path.add(new Edge(x, y));
            int previousX = prevX[x][y];
            int previousY = prevY[x][y];
            x = previousX;
            y = previousY;
        }

        Collections.reverse(path);
        return path;
    }
}
