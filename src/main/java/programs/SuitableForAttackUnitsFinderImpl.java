package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    /*
     * unitsByRow - три столбца армии-цели (одинаковый x внутри списка).
     * Армия компьютера стоит слева (x = 0..2), к атакующим ближе всего столбец x = 2.
     * Армия игрока стоит справа (x = 24..26), к атакующим ближе столбец x = 24.
     * Юнит закрыт, если в соседнем столбце со стороны атакующих на той же y стоит живой союзник.
     */
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> result = new ArrayList<>();
        if (unitsByRow == null || unitsByRow.isEmpty()) {
            return result;
        }

        int frontRow = isLeftArmyTarget ? unitsByRow.size() - 1 : 0;
        int towardsAttacker = isLeftArmyTarget ? 1 : -1;

        for (int i = 0; i < unitsByRow.size(); i++) {
            // клетки (по y), закрытые соседним столбцом; у переднего столбца закрывать некому
            Set<Integer> covered = i == frontRow
                    ? Set.of()
                    : aliveYs(unitsByRow.get(i + towardsAttacker));

            for (Unit unit : unitsByRow.get(i)) {
                if (unit != null && unit.isAlive() && !covered.contains(unit.getyCoordinate())) {
                    result.add(unit);
                }
            }
        }
        return result;
    }

    private Set<Integer> aliveYs(List<Unit> row) {
        Set<Integer> ys = new HashSet<>();
        for (Unit unit : row) {
            if (unit != null && unit.isAlive()) {
                ys.add(unit.getyCoordinate());
            }
        }
        return ys;
    }
}
