package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_UNITS_PER_TYPE = 11;
    private static final int ARMY_WIDTH = 3;
    private static final int FIELD_HEIGHT = 21;

    private static final Comparator<Unit> BY_EFFICIENCY = Comparator
            .comparingDouble((Unit u) -> (double) u.getBaseAttack() / u.getCost())
            .thenComparingDouble(u -> (double) u.getHealth() / u.getCost())
            .thenComparingInt(Unit::getCost)
            .reversed();

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> types = unitList.stream()
                .sorted(BY_EFFICIENCY)
                .toList();

        List<int[]> cells = IntStream.range(0, ARMY_WIDTH * FIELD_HEIGHT)
                .mapToObj(i -> new int[]{i / FIELD_HEIGHT, i % FIELD_HEIGHT})
                .collect(Collectors.toCollection(ArrayList::new));
        Collections.shuffle(cells);

        List<Unit> units = new ArrayList<>();
        int pointsLeft = maxPoints;
        for (Unit type : types) {
            int count = Math.min(MAX_UNITS_PER_TYPE, pointsLeft / type.getCost());
            count = Math.min(count, cells.size() - units.size());
            for (int i = 1; i <= count; i++) {
                int[] cell = cells.get(units.size());
                units.add(copy(type, type.getUnitType() + " " + i, cell[0], cell[1]));
            }
            pointsLeft -= count * type.getCost();
        }

        Army army = new Army(units);
        army.setPoints(maxPoints - pointsLeft);
        return army;
    }

    private Unit copy(Unit type, String name, int x, int y) {
        return new Unit(name, type.getUnitType(), type.getHealth(), type.getBaseAttack(), type.getCost(),
                type.getAttackType(), type.getAttackBonuses(), type.getDefenceBonuses(), x, y);
    }
}
