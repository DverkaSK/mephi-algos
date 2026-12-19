package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.Program;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulateBattleImplTest {

    // запись лога: кто ходил и в кого попал
    private final List<String> log = new ArrayList<>();
    private final List<Unit> targets = new ArrayList<>();

    /*
     * Упрощённая программа юнита: бьёт первого живого врага на свою атаку.
     * Если живых врагов нет - возвращает null, как настоящие программы игры.
     */
    private static class HitFirstAlive extends Program {
        private int cursor;

        HitFirstAlive(Unit unit, Army ally, Army enemy) {
            super(unit, ally, enemy, null);
        }

        @Override
        public Unit attack() {
            List<Unit> enemies = enemyArmy.getUnits();
            while (cursor < enemies.size() && !enemies.get(cursor).isAlive()) {
                cursor++;
            }
            if (cursor == enemies.size()) {
                return null;
            }
            Unit target = enemies.get(cursor);
            target.setHealth(target.getHealth() - unit.getBaseAttack());
            if (target.getHealth() <= 0) {
                target.setAlive(false);
            }
            return target;
        }
    }

    private SimulateBattleImpl simulator() throws Exception {
        SimulateBattleImpl simulator = new SimulateBattleImpl();
        PrintBattleLog printer = (unit, target) -> {
            // мёртвый юнит ходить не должен ни в одном сценарии
            assertTrue(unit.isAlive(), unit.getName() + " ходит мёртвым");
            log.add(unit.getName());
            targets.add(target);
        };
        // игра подставляет лог так же, через поле printBattleLog
        Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(simulator, printer);
        return simulator;
    }

    private Army army(Unit... units) {
        return new Army(new ArrayList<>(List.of(units)));
    }

    private void arm(Army a, Army b) {
        for (Unit u : a.getUnits()) {
            u.setProgram(new HitFirstAlive(u, a, b));
        }
        for (Unit u : b.getUnits()) {
            u.setProgram(new HitFirstAlive(u, b, a));
        }
    }

    @Test
    void armiesTakeTurnsStrongestFirst() throws Exception {
        Army player = army(TestUnits.unit("p1", 100, 1, 0, 0), TestUnits.unit("p5", 100, 5, 0, 0),
                TestUnits.unit("p3", 100, 3, 0, 0));
        Army computer = army(TestUnits.unit("c2", 100, 2, 0, 0), TestUnits.unit("c4", 100, 4, 0, 0),
                TestUnits.unit("c6", 100, 6, 0, 0));
        arm(player, computer);

        // c2 получает удары 5 + 3 + 1 и погибает раньше, чем до него дойдёт очередь
        player.getUnits().forEach(u -> u.setHealth(1000));
        computer.getUnits().get(0).setHealth(5 + 3 + 1);
        computer.getUnits().get(1).setHealth(1);
        computer.getUnits().get(2).setHealth(1);

        simulator().simulate(player, computer);

        assertEquals(List.of("p5", "c6", "p3", "c4", "p1"), log.subList(0, 5));
        assertFalse(log.contains("c2"));
    }

    @Test
    void unitKilledBeforeItsTurnDoesNotMove() throws Exception {
        Unit strong = TestUnits.unit("strong", 100, 50, 0, 0);
        Unit weak = TestUnits.unit("weak", 10, 1, 0, 0);
        Unit victim = TestUnits.unit("victim", 10, 9, 0, 0);
        Unit other = TestUnits.unit("other", 1000, 1, 0, 0);
        Army player = army(strong, weak);
        Army computer = army(victim, other);
        arm(player, computer);

        simulator().simulate(player, computer);

        // strong первым ходом убивает victim, и victim ни разу не ходит
        assertEquals("strong", log.get(0));
        assertFalse(log.contains("victim"));
        assertFalse(victim.isAlive());
    }

    @Test
    void biggerArmyFinishesItsMovesInARow() throws Exception {
        Army player = army(TestUnits.unit("p1", 1000, 3, 0, 0), TestUnits.unit("p2", 1000, 2, 0, 0),
                TestUnits.unit("p3", 1000, 1, 0, 0));
        Army computer = army(TestUnits.unit("c1", 6, 1, 0, 0));
        arm(player, computer);

        simulator().simulate(player, computer);

        assertEquals(List.of("p1", "c1", "p2", "p3"), log);
        assertFalse(computer.getUnits().get(0).isAlive());
    }

    @Test
    void roundIsFinishedAfterEnemyArmyIsDestroyed() throws Exception {
        // как в демо-видео: последний враг убит, остальные доходят раунд без цели
        Army player = army(TestUnits.unit("killer", 100, 10, 0, 0), TestUnits.unit("late1", 100, 2, 0, 0),
                TestUnits.unit("late2", 100, 1, 0, 0));
        Army computer = army(TestUnits.unit("c1", 5, 1, 0, 0));
        arm(player, computer);

        simulator().simulate(player, computer);

        assertEquals(List.of("killer", "late1", "late2"), log);
        assertNull(targets.get(1));
        assertNull(targets.get(2));
    }

    @Test
    void severalDeathsInOneRoundOnBothSides() throws Exception {
        // за первый раунд гибнут по два юнита с каждой стороны, оба - до своего хода
        Unit p1 = TestUnits.unit("p1", 1, 9, 0, 0);
        Unit p2 = TestUnits.unit("p2", 1, 8, 0, 0);
        Unit p3 = TestUnits.unit("p3", 100, 7, 0, 0);
        Unit c1 = TestUnits.unit("c1", 1, 6, 0, 0);
        Unit c2 = TestUnits.unit("c2", 1, 5, 0, 0);
        Unit c3 = TestUnits.unit("c3", 100, 4, 0, 0);
        Army player = army(p1, p2, p3);
        Army computer = army(c1, c2, c3);
        arm(player, computer);

        simulator().simulate(player, computer);

        // p1 убивает c1, c2 убивает p1, p2 убивает c2, c3 убивает p2, дальше p3 против c3
        assertEquals(List.of("p1", "c2", "p2", "c3", "p3"), log.subList(0, 5));
        assertFalse(log.contains("c1"));
        assertTrue(p3.isAlive() != c3.isAlive());
    }

    @Test
    void battleOverManyRounds() throws Exception {
        // 1 на 1: игроку нужно 10 ударов, значит 10 раундов, а компьютер успеет сходить 9 раз
        Army player = army(TestUnits.unit("p", 100, 1, 0, 0));
        Army computer = army(TestUnits.unit("c", 10, 1, 0, 0));
        arm(player, computer);

        simulator().simulate(player, computer);

        assertEquals(19, log.size());
        for (int i = 0; i < log.size(); i++) {
            assertEquals(i % 2 == 0 ? "p" : "c", log.get(i));
        }
    }

    @Test
    void unitWithoutTargetSkipsAndBattleGoesOn() throws Exception {
        Unit blocked = TestUnits.unit("blocked", 100, 9, 0, 0);
        Unit fighter = TestUnits.unit("fighter", 100, 5, 0, 0);
        Unit enemy = TestUnits.unit("enemy", 10, 1, 0, 0);
        Army player = army(blocked, fighter);
        Army computer = army(enemy);
        arm(player, computer);
        // этот юнит никогда не находит цель
        blocked.setProgram(new Program(blocked, player, computer, null) {
            @Override
            public Unit attack() {
                return null;
            }
        });

        simulator().simulate(player, computer);

        assertFalse(enemy.isAlive());
        assertEquals("blocked", log.get(0));
        assertNull(targets.get(0));
    }

    @Test
    void emptyArmyMeansNoBattle() throws Exception {
        Army player = army(TestUnits.unit("p", 10, 1, 0, 0));
        Army computer = army();
        arm(player, computer);

        simulator().simulate(player, computer);

        assertTrue(log.isEmpty());
    }

    @Test
    void bigBattleFinishesFast() {
        Unit[] players = new Unit[5000];
        Unit[] computers = new Unit[5000];
        for (int i = 0; i < 5000; i++) {
            players[i] = TestUnits.unit("p" + i, 30, 1 + i % 5, 0, 0);
            computers[i] = TestUnits.unit("c" + i, 30, 1 + i % 5, 0, 0);
        }
        Army player = army(players);
        Army computer = army(computers);
        arm(player, computer);

        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> simulator().simulate(player, computer));
        boolean playerAlive = player.getUnits().stream().anyMatch(Unit::isAlive);
        boolean computerAlive = computer.getUnits().stream().anyMatch(Unit::isAlive);
        assertTrue(playerAlive != computerAlive, "бой должен закончиться победой одной из армий");
    }
}
