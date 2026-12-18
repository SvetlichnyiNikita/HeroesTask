package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GeneratePresetImplTest {
    private final GeneratePresetImpl generator = new GeneratePresetImpl();

    @Test
    void prefersAttackThenHealthPerPoint() {
        Unit cheap = type("Archer", 8, 2, 20);
        Unit healthy = type("Knight", 50, 5, 50);
        Unit strong = type("Swordsman", 10, 4, 20);

        Army army = generator.generate(List.of(cheap, healthy, strong), 270);

        assertEquals(12, army.getUnits().size());
        assertEquals(270, army.getPoints());
        assertEquals(11, count(army, "Swordsman"));
        assertEquals(1, count(army, "Knight"));
        assertEquals(0, count(army, "Archer"));
    }

    @Test
    void respectsBudgetAndTypeLimitsWithGamePrototypes() {
        List<Unit> types = List.of(type("Knight", 30, 5, 50), type("Swordsman", 20, 4, 40),
                type("Pikeman", 15, 3, 30), type("Archer", 10, 2, 20));

        Army army = generator.generate(types, 1500);

        assertEquals(1500, army.getPoints());
        assertEquals(42, army.getUnits().size());
        assertEquals(11, count(army, "Knight"));
        assertEquals(11, count(army, "Swordsman"));
        assertEquals(11, count(army, "Pikeman"));
        assertEquals(9, count(army, "Archer"));
        assertEquals(army.getPoints(), army.getUnits().stream().mapToInt(Unit::getCost).sum());
    }

    @Test
    void givesEachUnitItsOwnNameAndCell() {
        Unit prototype = type("Archer", 10, 2, 20);
        prototype.getAttackBonuses().put("Knight", 1.5);
        Army army = generator.generate(List.of(prototype, type("Knight", 30, 5, 50),
                type("Pikeman", 15, 3, 30), type("Swordsman", 20, 4, 40)), 5000);
        Set<String> names = new HashSet<>();
        Set<String> cells = new HashSet<>();

        assertEquals(44, army.getUnits().size());
        for (Unit unit : army.getUnits()) {
            assertTrue(names.add(unit.getName()));
            assertTrue(cells.add(unit.getxCoordinate() + "," + unit.getyCoordinate()));
            assertTrue(unit.getxCoordinate() >= 0 && unit.getxCoordinate() <= 2);
            assertTrue(unit.getyCoordinate() >= 0 && unit.getyCoordinate() < 21);
            assertTrue(unit.isAlive());
        }
        Unit archer = army.getUnits().stream().filter(unit -> unit.getUnitType().equals("Archer"))
                .findFirst().orElseThrow();
        assertNotSame(prototype, archer);
        assertEquals(prototype.getAttackBonuses(), archer.getAttackBonuses());
        archer.getAttackBonuses().clear();
        assertFalse(prototype.getAttackBonuses().isEmpty());
    }

    @Test
    void buysCheaperUnitsWhenRemainingBudgetIsInsufficientForBestType() {
        Army army = generator.generate(List.of(type("Knight", 30, 15, 50), type("Archer", 10, 2, 20)), 72);
        assertEquals(70, army.getPoints());
        assertEquals(1, count(army, "Knight"));
        assertEquals(1, count(army, "Archer"));
    }

    @Test
    void handlesEmptyListAndSmallBudgetWithoutChangingInput() {
        List<Unit> types = new ArrayList<>(List.of(type("Archer", 10, 2, 20), type("Knight", 30, 5, 50)));
        List<Unit> original = new ArrayList<>(types);
        assertTrue(generator.generate(types, 19).getUnits().isEmpty());
        assertEquals(0, generator.generate(types, 0).getPoints());
        assertTrue(generator.generate(List.of(), 1500).getUnits().isEmpty());
        generator.generate(types, 1500);
        assertEquals(original, types);
    }

    @Test
    void duplicateTypeStillHasOneSharedLimit() {
        Army army = generator.generate(List.of(type("Archer", 10, 2, 20), type("Archer", 8, 2, 10)), 1000);
        assertEquals(11, count(army, "Archer"));
        assertEquals(110, army.getPoints());
    }

    private long count(Army army, String unitType) {
        return army.getUnits().stream().filter(unit -> unit.getUnitType().equals(unitType)).count();
    }

    private Unit type(String name, int health, int attack, int cost) {
        return new Unit(name, name, health, attack, cost, "Close combat",
                new HashMap<>(), new HashMap<>(), 0, 0);
    }
}
