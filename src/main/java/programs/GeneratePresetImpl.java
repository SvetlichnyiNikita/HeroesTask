package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int TYPE_LIMIT = 11;
    private static final int COLUMNS = 3;
    private static final int HEIGHT = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> types = new ArrayList<>();
        for (Unit unit : unitList) {
            if (unit.getCost() > 0) {
                types.add(unit);
            }
        }
        types.sort(Comparator.comparingDouble((Unit unit) -> (double) unit.getBaseAttack() / unit.getCost())
                .reversed()
                .thenComparing(Comparator.comparingDouble((Unit unit) -> (double) unit.getHealth() / unit.getCost())
                        .reversed()));

        int remaining = Math.max(0, maxPoints);
        List<Unit> units = new ArrayList<>();
        Map<String, Integer> counts = new HashMap<>();
        for (Unit type : types) {
            int bought = counts.getOrDefault(type.getUnitType(), 0);
            int count = Math.min(TYPE_LIMIT - bought, remaining / type.getCost());
            count = Math.min(count, COLUMNS * HEIGHT - units.size());
            for (int i = 0; i < count; i++) {
                units.add(createUnit(type, bought + i + 1, units.size()));
            }
            counts.put(type.getUnitType(), bought + count);
            remaining -= count * type.getCost();
        }

        Army army = new Army(units);
        army.setPoints(Math.max(0, maxPoints) - remaining);
        return army;
    }

    private Unit createUnit(Unit type, int number, int position) {
        int x = COLUMNS - 1 - position % COLUMNS;
        int rowPosition = position / COLUMNS;
        int evenCells = (HEIGHT + 1) / 2;
        // Сначала расставляем юнитов через клетку, оставляя проходы.
        int y = rowPosition < evenCells ? rowPosition * 2 : (rowPosition - evenCells) * 2 + 1;
        return new Unit(type.getUnitType() + " " + number, type.getUnitType(),
                type.getHealth(), type.getBaseAttack(), type.getCost(), type.getAttackType(),
                type.getAttackBonuses() == null ? new HashMap<>() : new HashMap<>(type.getAttackBonuses()),
                type.getDefenceBonuses() == null ? new HashMap<>() : new HashMap<>(type.getDefenceBonuses()), x, y);
    }
}
