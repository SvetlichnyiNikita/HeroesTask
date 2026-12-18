package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UnitTargetPathFinderImplTest {
    private final UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();

    @Test
    void findsDiagonalShortestPathIncludingEndpoints() {
        Unit start = unit(1, 1);
        Unit target = unit(4, 4);
        List<Edge> path = finder.getTargetPath(start, target, List.of(start, target));

        assertEquals(List.of("1,1", "2,2", "3,3", "4,4"), coordinates(path));
    }

    @Test
    void walksAroundLivingObstacle() {
        Unit start = unit(0, 0);
        Unit target = unit(2, 0);
        Unit obstacle = unit(1, 0);
        List<Edge> path = finder.getTargetPath(start, target, List.of(start, obstacle, target));

        assertEquals(List.of("0,0", "1,1", "2,0"), coordinates(path));
    }

    @Test
    void returnsEmptyPathWhenStartIsSurrounded() {
        Unit start = unit(0, 0);
        Unit target = unit(5, 5);
        assertTrue(finder.getTargetPath(start, target,
                List.of(start, target, unit(0, 1), unit(1, 0), unit(1, 1))).isEmpty());
    }

    @Test
    void deadUnitDoesNotBlockPath() {
        Unit start = unit(0, 0);
        Unit target = unit(2, 2);
        Unit corpse = unit(1, 1);
        corpse.setAlive(false);

        assertEquals(List.of("0,0", "1,1", "2,2"),
                coordinates(finder.getTargetPath(start, target, List.of(start, corpse, target))));
    }

    @Test
    void handlesSameCellAndInvalidCoordinates() {
        Unit start = unit(26, 20);
        assertEquals(List.of("26,20"), coordinates(finder.getTargetPath(start, start, List.of(start))));
        assertTrue(finder.getTargetPath(start, unit(27, 21), List.of(start)).isEmpty());
    }

    @Test
    void shortestPathAlongBoardWithWallAndGap() {
        Unit start = unit(0, 0);
        Unit target = unit(26, 0);
        List<Unit> units = new ArrayList<>(List.of(start, target));
        for (int y = 0; y < 20; y++) {
            units.add(unit(13, y));
        }

        List<Edge> path = finder.getTargetPath(start, target, units);

        assertEquals(41, path.size());
        assertEquals("0,0", coordinates(path).get(0));
        assertEquals("26,0", coordinates(path).get(path.size() - 1));
        assertTrue(coordinates(path).contains("13,20"));
        for (int i = 1; i < path.size(); i++) {
            Edge previous = path.get(i - 1);
            Edge current = path.get(i);
            assertEquals(1, Math.max(Math.abs(current.getX() - previous.getX()),
                    Math.abs(current.getY() - previous.getY())));
        }
    }

    @Test
    void repeatedlySearchesAcrossFullBoard() {
        assertTimeout(Duration.ofSeconds(5), () -> {
            Unit start = unit(0, 0);
            Unit target = unit(26, 20);
            for (int i = 0; i < 500; i++) {
                assertEquals(27, finder.getTargetPath(start, target, List.of(start, target)).size());
            }
        });
    }

    private List<String> coordinates(List<Edge> path) {
        return path.stream().map(edge -> edge.getX() + "," + edge.getY()).toList();
    }

    private Unit unit(int x, int y) {
        return new Unit("Unit " + x + "," + y, "Knight", 10, 1, 10, "Close combat",
                Map.of(), Map.of(), x, y);
    }
}
