package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> suitable = new ArrayList<>();
        int direction = isLeftArmyTarget ? 1 : -1;
        Set<Cell> occupied = new HashSet<>();
        for (List<Unit> row : unitsByRow) {
            for (Unit unit : row) {
                if (unit.isAlive()) {
                    occupied.add(new Cell(unit.getxCoordinate(), unit.getyCoordinate()));
                }
            }
        }
        for (List<Unit> row : unitsByRow) {
            for (Unit unit : row) {
                Cell neighbour = new Cell(unit.getxCoordinate() + direction, unit.getyCoordinate());
                if (unit.isAlive() && !occupied.contains(neighbour)) {
                    suitable.add(unit);
                }
            }
        }
        return suitable;
    }

    private record Cell(int x, int y) {
    }
}
