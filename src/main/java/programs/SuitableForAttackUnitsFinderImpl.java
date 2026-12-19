package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        List<Unit> result = new ArrayList<>();
        if (unitsByRow == null || unitsByRow.isEmpty()) {
            return result;
        }

        int frontRow = isLeftArmyTarget ? unitsByRow.size() - 1 : 0;
        int towardsAttacker = isLeftArmyTarget ? 1 : -1;

        for (int i = 0; i < unitsByRow.size(); i++) {
            Set<Integer> covered = i == frontRow
                    ? Set.of()
                    : aliveYs(unitsByRow.get(i + towardsAttacker));

            unitsByRow.get(i).stream()
                    .filter(unit -> isAlive(unit) && !covered.contains(unit.getyCoordinate()))
                    .forEach(result::add);
        }
        return result;
    }

    private Set<Integer> aliveYs(List<Unit> row) {
        return row.stream()
                .filter(this::isAlive)
                .map(Unit::getyCoordinate)
                .collect(Collectors.toSet());
    }

    private boolean isAlive(Unit unit) {
        return unit != null && unit.isAlive();
    }
}
