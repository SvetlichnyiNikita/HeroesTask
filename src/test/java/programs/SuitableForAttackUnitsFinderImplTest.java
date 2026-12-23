package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SuitableForAttackUnitsFinderImplTest {
    private final SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();

    @Test
    void leftArmyIsProtectedByNeighbourOnTheRight() {
        Unit back = unit(0, 0);
        Unit middle = unit(1, 0);
        Unit front = unit(2, 0);
        List<List<Unit>> columns = List.of(List.of(back), List.of(middle), List.of(front));

        assertEquals(List.of(front), finder.getSuitableUnits(columns, true));
    }

    @Test
    void rightArmyIsProtectedByNeighbourOnTheLeft() {
        Unit front = unit(24, 5);
        Unit middle = unit(25, 5);
        Unit back = unit(26, 5);

        assertEquals(List.of(front),
                finder.getSuitableUnits(List.of(List.of(front), List.of(middle), List.of(back)), false));
    }

    @Test
    void gapBetweenUnitsLeavesBothExposed() {
        Unit leftBack = unit(0, 4);
        Unit leftFront = unit(2, 4);
        Unit rightFront = unit(24, 4);
        Unit rightBack = unit(26, 4);

        assertEquals(List.of(leftBack, leftFront),
                finder.getSuitableUnits(List.of(List.of(leftBack), List.of(), List.of(leftFront)), true));
        assertEquals(List.of(rightFront, rightBack),
                finder.getSuitableUnits(List.of(List.of(rightFront), List.of(), List.of(rightBack)), false));
    }

    @Test
    void verticalAndDiagonalNeighboursDoNotProtectUnit() {
        Unit target = unit(0, 4);
        Unit vertical = unit(0, 5);
        Unit diagonal = unit(1, 3);

        assertEquals(List.of(vertical, target, diagonal),
                finder.getSuitableUnits(List.of(List.of(vertical, target), List.of(diagonal)), true));
    }

    @Test
    void protectionDoesNotDependOnHowTheInputIsGrouped() {
        Unit protectedUnit = unit(1, 7);
        Unit defender = unit(2, 7);

        assertEquals(List.of(defender),
                finder.getSuitableUnits(List.of(List.of(defender, protectedUnit)), true));
    }

    @Test
    void deadUnitsAreNeitherTargetsNorCover() {
        Unit living = unit(0, 2);
        Unit dead = unit(1, 2);
        dead.setAlive(false);
        assertEquals(List.of(living), finder.getSuitableUnits(List.of(List.of(living), List.of(dead)), true));
        assertTrue(finder.getSuitableUnits(List.of(List.of(dead), List.of()), false).isEmpty());
        assertTrue(finder.getSuitableUnits(List.of(), true).isEmpty());
    }

    private Unit unit(int x, int y) {
        return new Unit("Unit " + x + "," + y, "Knight", 10, 1, 10, "Close combat",
                Map.of(), Map.of(), x, y);
    }
}
