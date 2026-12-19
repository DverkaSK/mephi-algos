package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_UNITS_PER_TYPE = 11;
    private static final int ARMY_WIDTH = 3;   // армия компьютера стоит на x = 0..2
    private static final int FIELD_HEIGHT = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        // 1. Сначала самые выгодные типы: больше атаки за очко, при равенстве - больше здоровья за очко.
        //    Если и это равно, сначала дорогой тип, а дешёвые потом добирают остаток очков.
        List<Unit> types = new ArrayList<>(unitList);
        types.sort(Comparator
                .comparingDouble((Unit u) -> (double) u.getBaseAttack() / u.getCost())
                .thenComparingDouble(u -> (double) u.getHealth() / u.getCost())
                .thenComparingInt(Unit::getCost)
                .reversed());

        // 2. Свободные клетки в случайном порядке, чтобы каждый раз была новая расстановка
        List<int[]> cells = new ArrayList<>();
        for (int x = 0; x < ARMY_WIDTH; x++) {
            for (int y = 0; y < FIELD_HEIGHT; y++) {
                cells.add(new int[]{x, y});
            }
        }
        Collections.shuffle(cells);

        // 3. Жадно берём каждый тип в максимально возможном количестве.
        //    Сколько штук влезет, считаем сразу делением, а не добавляем по одному.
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
