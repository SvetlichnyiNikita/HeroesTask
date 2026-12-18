package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog; // Игра передаёт сюда свой логгер.

    public SimulateBattleImpl() {
    }

    SimulateBattleImpl(PrintBattleLog printBattleLog) {
        this.printBattleLog = printBattleLog;
    }

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> playerOrder = new ArrayList<>(playerArmy.getUnits());
        List<Unit> computerOrder = new ArrayList<>(computerArmy.getUnits());
        List<Unit> allUnits = new ArrayList<>(playerOrder);
        allUnits.addAll(computerOrder);
        playerOrder.removeIf(unit -> !canAct(unit));
        computerOrder.removeIf(unit -> !canAct(unit));

        Set<Unit> playerAlive = new HashSet<>(playerOrder);
        Set<Unit> computerAlive = new HashSet<>(computerOrder);
        Comparator<Unit> attackOrder = Comparator.comparingInt(Unit::getBaseAttack).reversed();

        while (!playerAlive.isEmpty() && !computerAlive.isEmpty()) {
            playerOrder.removeIf(unit -> !playerAlive.contains(unit));
            computerOrder.removeIf(unit -> !computerAlive.contains(unit));
            playerOrder.sort(attackOrder);
            computerOrder.sort(attackOrder);

            Queue<Unit> playerTurns = new ArrayDeque<>(playerOrder);
            Queue<Unit> computerTurns = new ArrayDeque<>(computerOrder);
            boolean playerTurn = playerOrder.get(0).getBaseAttack() >= computerOrder.get(0).getBaseAttack();
            List<UnitState> beforeRound = snapshot(allUnits);

            while (!playerAlive.isEmpty() && !computerAlive.isEmpty()) {
                Unit attacker = playerTurn ? nextUnit(playerTurns, playerAlive) : nextUnit(computerTurns, computerAlive);
                if (attacker == null) {
                    playerTurn = !playerTurn;
                    attacker = playerTurn ? nextUnit(playerTurns, playerAlive) : nextUnit(computerTurns, computerAlive);
                }
                if (attacker == null || playerAlive.isEmpty() || computerAlive.isEmpty()) {
                    break;
                }
                if (Thread.interrupted()) {
                    throw new InterruptedException();
                }

                Unit target = attacker.getProgram().attack();
                if (printBattleLog != null) {
                    printBattleLog.printBattleLog(attacker, target);
                }
                removeUnavailable(attacker, playerAlive, computerAlive);
                removeUnavailable(target, playerAlive, computerAlive);
                playerTurn = !playerTurn;
            }

            // Если за раунд ничего не изменилось, продолжение повторит ту же ситуацию.
            if (beforeRound.equals(snapshot(allUnits))) {
                break;
            }
        }
    }

    private boolean canAct(Unit unit) {
        return unit.isAlive() && unit.getProgram() != null;
    }

    private Unit nextUnit(Queue<Unit> turns, Set<Unit> alive) {
        while (!turns.isEmpty()) {
            Unit unit = turns.remove();
            if (canAct(unit)) {
                return unit;
            }
            alive.remove(unit);
        }
        return null;
    }

    private void removeUnavailable(Unit unit, Set<Unit> playerAlive, Set<Unit> computerAlive) {
        if (unit != null && !canAct(unit)) {
            playerAlive.remove(unit);
            computerAlive.remove(unit);
        }
    }

    private List<UnitState> snapshot(List<Unit> units) {
        List<UnitState> states = new ArrayList<>();
        for (Unit unit : units) {
            states.add(new UnitState(unit.getHealth(), unit.getxCoordinate(), unit.getyCoordinate(), unit.isAlive()));
        }
        return states;
    }

    private record UnitState(int health, int x, int y, boolean alive) {
    }
}
