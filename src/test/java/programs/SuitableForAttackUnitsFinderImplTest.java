package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SuitableForAttackUnitsFinderImplTest {
    private final SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();

    @Test
    void leftTargetHasNoLivingNeighbourAtSmallerY() {
        Unit first = unit(0, 0);
        Unit covered = unit(0, 1);
        Unit gap = unit(0, 3);
        List<List<Unit>> rows = List.of(List.of(covered, gap, first), List.of(), List.of());

        assertEquals(List.of(gap, first), finder.getSuitableUnits(rows, true));
    }

    @Test
    void rightTargetHasNoLivingNeighbourAtLargerY() {
        Unit covered = unit(24, 4);
        Unit visible = unit(24, 5);
        Unit gap = unit(24, 9);
        Unit otherRow = unit(25, 4);

        assertEquals(List.of(gap, visible, otherRow),
                finder.getSuitableUnits(List.of(List.of(gap, covered, visible), List.of(otherRow), List.of()), false));
    }

    @Test
    void deadUnitsAreNeitherTargetsNorCover() {
        Unit living = unit(0, 2);
        Unit dead = unit(0, 1);
        dead.setAlive(false);
        assertEquals(List.of(living), finder.getSuitableUnits(List.of(List.of(living, dead)), true));
        assertTrue(finder.getSuitableUnits(List.of(List.of(dead), List.of()), false).isEmpty());
        assertTrue(finder.getSuitableUnits(List.of(), true).isEmpty());
    }

    private Unit unit(int x, int y) {
        return new Unit("Unit " + x + "," + y, "Knight", 10, 1, 10, "Close combat",
                Map.of(), Map.of(), x, y);
    }
}
