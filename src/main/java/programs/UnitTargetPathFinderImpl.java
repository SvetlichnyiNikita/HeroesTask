package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();
        if (!insideField(startX, startY) || !insideField(targetX, targetY)) {
            return Collections.emptyList();
        }
        Edge start = new Edge(startX, startY);
        if (startX == targetX && startY == targetY) {
            return List.of(start);
        }

        boolean[][] occupied = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            int x = unit.getxCoordinate();
            int y = unit.getyCoordinate();
            if (unit.isAlive() && insideField(x, y)) {
                occupied[x][y] = true;
            }
        }
        occupied[startX][startY] = false;
        occupied[targetX][targetY] = false;

        Edge[][] previous = new Edge[WIDTH][HEIGHT];
        previous[startX][startY] = start;
        Queue<Edge> queue = new ArrayDeque<>();
        queue.add(start);

        while (!queue.isEmpty()) {
            Edge current = queue.remove();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    int x = current.getX() + dx;
                    int y = current.getY() + dy;
                    if (insideField(x, y) && !occupied[x][y] && previous[x][y] == null) {
                        Edge next = new Edge(x, y);
                        previous[x][y] = current;
                        if (x == targetX && y == targetY) {
                            return restorePath(next, start, previous);
                        }
                        queue.add(next);
                    }
                }
            }
        }
        return Collections.emptyList();
    }

    private boolean insideField(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private List<Edge> restorePath(Edge current, Edge start, Edge[][] previous) {
        List<Edge> path = new ArrayList<>();
        while (current != start) {
            path.add(current);
            current = previous[current.getX()][current.getY()];
        }
        path.add(start);
        Collections.reverse(path);
        return path;
    }
}
