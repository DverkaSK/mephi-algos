package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static programs.TestUnits.at;
import static programs.TestUnits.dead;

class UnitTargetPathFinderImplTest {

    private final UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();

    // путь начинается у атакующего, кончается на цели, каждый шаг - в соседнюю клетку
    private void checkPath(List<Edge> path, Unit from, Unit to, List<Unit> units) {
        assertFalse(path.isEmpty());
        assertEquals(from.getxCoordinate(), path.get(0).getX());
        assertEquals(from.getyCoordinate(), path.get(0).getY());
        assertEquals(to.getxCoordinate(), path.get(path.size() - 1).getX());
        assertEquals(to.getyCoordinate(), path.get(path.size() - 1).getY());
        for (int i = 1; i < path.size(); i++) {
            int dx = Math.abs(path.get(i).getX() - path.get(i - 1).getX());
            int dy = Math.abs(path.get(i).getY() - path.get(i - 1).getY());
            assertTrue(Math.max(dx, dy) == 1, "шаг больше чем на одну клетку");
        }
        for (int i = 1; i < path.size() - 1; i++) {
            Edge e = path.get(i);
            for (Unit u : units) {
                boolean occupied = u.isAlive() && u.getxCoordinate() == e.getX() && u.getyCoordinate() == e.getY();
                assertFalse(occupied, "путь проходит через юнита");
            }
        }
    }

    @Test
    void exampleFromTask() {
        Unit attacker = at(1, 2);
        Unit target = at(0, 0);
        List<Unit> units = List.of(attacker, target);

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        assertEquals(3, path.size());
        checkPath(path, attacker, target, units);
    }

    @Test
    void straightAcrossEmptyField() {
        Unit attacker = at(24, 10);
        Unit target = at(2, 4);
        List<Unit> units = List.of(attacker, target);

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        // по диагонали можно, поэтому длина = max(|dx|, |dy|) шагов
        assertEquals(22 + 1, path.size());
        checkPath(path, attacker, target, units);
    }

    @Test
    void goesAroundWall() {
        Unit attacker = at(10, 10);
        Unit target = at(14, 10);
        List<Unit> units = new ArrayList<>(List.of(attacker, target));
        for (int y = 0; y < 21; y++) {
            if (y != 2) {
                units.add(at(12, y)); // стена на x = 12 с проходом на y = 2
            }
        }

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        checkPath(path, attacker, target, units);
        assertTrue(path.stream().anyMatch(e -> e.getX() == 12 && e.getY() == 2));
        // 10,10 -> 12,2 занимает 8 шагов, обратно до 14,10 ещё 8
        assertEquals(16 + 1, path.size());
    }

    @Test
    void emptyWhenTargetIsSurrounded() {
        Unit attacker = at(20, 10);
        Unit target = at(5, 5);
        List<Unit> units = new ArrayList<>(List.of(attacker, target));
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0) {
                    units.add(at(5 + dx, 5 + dy));
                }
            }
        }

        assertTrue(finder.getTargetPath(attacker, target, units).isEmpty());
    }

    @Test
    void deadUnitsDoNotBlock() {
        Unit attacker = at(0, 0);
        Unit target = at(2, 0);
        List<Unit> units = List.of(attacker, target, dead(1, 0), dead(1, 1));

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        assertEquals(3, path.size());
        checkPath(path, attacker, target, units);
    }
}
