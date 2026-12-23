package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Program;
import com.battle.heroes.army.programs.computer.ComputerSwordsmanProgram;
import com.battle.heroes.army.programs.user.UserSwordsmanProgram;
import com.battle.heroes.util.GameSpeedUtil;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

class SimulateBattleImplTest {
    private final List<String> turns = new ArrayList<>();
    private final SimulateBattleImpl simulator = new SimulateBattleImpl((attacker, target) -> turns.add(attacker.getName()));

    @Test
    void sortsAlternatesAndSkipsUnitKilledBeforeItsTurn() throws InterruptedException {
        Unit p1 = unit("p1", 10, 9);
        Unit p2 = unit("p2", 10, 4);
        Unit c1 = unit("c1", 2, 8);
        Unit c2 = unit("c2", 2, 5);
        program(p1, () -> hit(c1, 2));
        program(p2, () -> hit(c2, 2));
        program(c1, () -> fail("Погибший юнит не должен ходить"));
        program(c2, () -> hit(p1, 1));

        Army players = army(p2, p1);
        Army computers = army(c2, c1);
        simulator.simulate(players, computers);

        assertEquals(List.of("p1", "c2", "p2"), turns);
        assertFalse(c1.isAlive());
        assertFalse(c2.isAlive());
        assertEquals(List.of(c2, c1), computers.getUnits());
    }

    @Test
    void remainingUnitsFinishTheirTurnsBeforeNextRound() throws InterruptedException {
        Unit p1 = unit("p1", 10, 9);
        Unit p2 = unit("p2", 10, 4);
        Unit p3 = unit("p3", 10, 2);
        Unit c1 = unit("c1", 4, 5);
        program(p1, () -> hit(c1, 1));
        program(p2, () -> hit(c1, 1));
        program(p3, () -> hit(c1, 1));
        program(c1, () -> hit(p1, 1));

        simulator.simulate(army(p2, p3, p1), army(c1));

        assertEquals(List.of("p1", "c1", "p2", "p3", "p1"), turns);
    }

    @Test
    void strongestUnitStartsTheRound() throws InterruptedException {
        Unit player = unit("player", 2, 3);
        Unit computer = unit("computer", 10, 7);
        program(player, () -> fail("Ход должен начать более сильный юнит"));
        program(computer, () -> hit(player, 2));

        simulator.simulate(army(player), army(computer));

        assertEquals(List.of("computer"), turns);
    }

    @Test
    void severalUnitsDieOnBothSidesDuringTheSameRound() throws InterruptedException {
        Unit p1 = unit("p1", 10, 10);
        Unit p2 = unit("p2", 2, 6);
        Unit p3 = unit("p3", 10, 4);
        Unit c1 = unit("c1", 2, 9);
        Unit c2 = unit("c2", 2, 7);
        Unit c3 = unit("c3", 2, 3);
        program(p1, () -> hit(c1.isAlive() ? c1 : c2, 2));
        program(p2, () -> fail("Погибший юнит не должен ходить"));
        program(p3, () -> hit(c3, 2));
        program(c1, () -> fail("Погибший юнит не должен ходить"));
        program(c2, () -> hit(p2, 2));
        program(c3, () -> fail("Погибший юнит не должен ходить"));

        simulator.simulate(army(p1, p2, p3), army(c1, c2, c3));

        assertEquals(List.of("p1", "c2", "p3", "p1"), turns);
        assertFalse(p2.isAlive());
        assertFalse(c1.isAlive());
        assertFalse(c2.isAlive());
        assertFalse(c3.isAlive());
        assertEquals(10, p1.getHealth());
        assertEquals(10, p3.getHealth());
    }

    @Test
    void logsSkippedTurnsAndStopsIfNoUnitCanFindATarget() throws InterruptedException {
        Unit player = unit("player", 10, 2);
        Unit computer = unit("computer", 10, 2);
        program(player, () -> null);
        program(computer, () -> null);
        List<Unit> targets = new ArrayList<>();
        SimulateBattleImpl battle = new SimulateBattleImpl((attacker, target) -> targets.add(target));

        battle.simulate(army(player), army(computer));

        assertEquals(2, targets.size());
        assertTrue(targets.stream().allMatch(target -> target == null));
        assertTrue(player.isAlive());
        assertTrue(computer.isAlive());
    }

    @Test
    void emptyOrIncapableArmyEndsBattleWithoutAttacks() throws InterruptedException {
        Unit player = unit("player", 10, 2);
        program(player, () -> fail("У противника нет живых юнитов с программой"));
        Unit dead = unit("dead", 0, 3);
        dead.setAlive(false);

        simulator.simulate(army(player), army());
        simulator.simulate(army(player), army(dead));
        simulator.simulate(army(player), army(unit("withoutProgram", 10, 3)));

        assertTrue(turns.isEmpty());
    }

    @Test
    void propagatesInterruptionFromGameProgram() {
        Unit player = unit("player", 10, 3);
        Unit computer = unit("computer", 10, 2);
        player.setProgram(new Program(player, army(player), army(computer), new GameSpeedUtil(0)) {
            @Override
            public Unit attack() throws InterruptedException {
                throw new InterruptedException("Game stopped");
            }
        });
        program(computer, () -> null);

        assertThrows(InterruptedException.class, () -> simulator.simulate(army(player), army(computer)));
    }

    @Test
    void handlesLargeArmies() {
        assertTimeout(Duration.ofSeconds(5), () -> {
            List<Unit> players = new ArrayList<>();
            List<Unit> computers = new ArrayList<>();
            for (int i = 0; i < 300; i++) {
                players.add(unit("p" + i, 1, 1));
                computers.add(unit("c" + i, 1, 1));
            }
            Queue<Unit> playerTargets = new ArrayDeque<>(computers);
            Queue<Unit> computerTargets = new ArrayDeque<>(players);
            players.forEach(unit -> program(unit, () -> hit(playerTargets.remove(), 1)));
            computers.forEach(unit -> program(unit, () -> hit(computerTargets.remove(), 1)));

            simulator.simulate(new Army(players), new Army(computers));

            assertEquals(599, turns.size());
            assertEquals(1, players.stream().filter(Unit::isAlive).count());
            assertEquals(0, computers.stream().filter(Unit::isAlive).count());
        });
    }

    @Test
    void largeArmiesCanFightForSeveralRounds() {
        assertTimeout(Duration.ofSeconds(5), () -> {
            List<Unit> players = new ArrayList<>();
            List<Unit> computers = new ArrayList<>();
            for (int i = 0; i < 300; i++) {
                players.add(unit("p" + i, 20, 1));
                computers.add(unit("c" + i, 20, 1));
            }
            Queue<Unit> playerTargets = new ArrayDeque<>(computers);
            Queue<Unit> computerTargets = new ArrayDeque<>(players);
            players.forEach(unit -> program(unit, () -> hitFirstTarget(playerTargets)));
            computers.forEach(unit -> program(unit, () -> hitFirstTarget(computerTargets)));

            simulator.simulate(new Army(players), new Army(computers));

            assertTrue(turns.size() >= 6000);
            assertTrue(playerTargets.isEmpty() || computerTargets.isEmpty());
        });
    }

    @Test
    void worksWithActualGameProgramsAndPathFinder() throws InterruptedException {
        Unit player = unit("player", 20, 5);
        Unit computer = unit("computer", 15, 3);
        player.setxCoordinate(24);
        player.setyCoordinate(10);
        computer.setxCoordinate(2);
        computer.setyCoordinate(10);
        Army players = army(player);
        Army computers = army(computer);
        GameSpeedUtil speed = new GameSpeedUtil(0);
        SuitableForAttackUnitsFinderImpl targets = new SuitableForAttackUnitsFinderImpl();
        UnitTargetPathFinderImpl paths = new UnitTargetPathFinderImpl();
        player.setProgram(new UserSwordsmanProgram(player, players, computers, speed, targets, paths));
        computer.setProgram(new ComputerSwordsmanProgram(computer, computers, players, speed, targets, paths));

        simulator.simulate(players, computers);

        assertFalse(computer.isAlive());
        assertTrue(player.isAlive());
        assertEquals(14, player.getHealth());
        assertEquals(List.of("player", "computer", "player", "computer", "player"), turns);
    }

    private Army army(Unit... units) {
        return new Army(new ArrayList<>(List.of(units)));
    }

    private Unit unit(String name, int health, int attack) {
        return new Unit(name, "Swordsman", health, attack, 10, "Close combat", Map.of(), Map.of(), 0, 0);
    }

    private void program(Unit unit, Supplier<Unit> attack) {
        unit.setProgram(new Program(unit, new Army(), new Army(), new GameSpeedUtil(0)) {
            @Override
            public Unit attack() {
                return attack.get();
            }
        });
    }

    private Unit hit(Unit target, int damage) {
        target.setHealth(target.getHealth() - damage);
        if (target.getHealth() <= 0) {
            target.setAlive(false);
        }
        return target;
    }

    private Unit hitFirstTarget(Queue<Unit> targets) {
        Unit target = hit(targets.element(), 1);
        if (!target.isAlive()) {
            targets.remove();
        }
        return target;
    }
}
