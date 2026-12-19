package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneratePresetImplTest {

    private final GeneratePresetImpl generator = new GeneratePresetImpl();

    private List<Unit> gameTypes() {
        // в том же порядке, в каком их передаёт игра
        return List.of(TestUnits.knight(), TestUnits.swordsman(), TestUnits.pikeman(), TestUnits.archer());
    }

    private Map<String, Long> countByType(Army army) {
        return army.getUnits().stream().collect(Collectors.groupingBy(Unit::getUnitType, Collectors.counting()));
    }

    @Test
    void orderOfTypesInInputDoesNotMatter() {
        List<Unit> reversed = List.of(TestUnits.archer(), TestUnits.pikeman(), TestUnits.swordsman(), TestUnits.knight());
        assertEquals(countByType(generator.generate(gameTypes(), 1500)), countByType(generator.generate(reversed, 1500)));
    }

    @Test
    void sameArmyAsInTheDemoVideo() {
        Army army = generator.generate(gameTypes(), 1500);

        // у всех типов атака/стоимость = 0.1, первым идёт всадник (здоровье/стоимость 0.6 против 0.5)
        assertEquals(Map.of("Knight", 11L, "Swordsman", 11L, "Pikeman", 11L, "Archer", 9L), countByType(army));
        assertEquals(1500, army.getPoints());
    }

    @Test
    void unitsStandOnDifferentCellsOfTheLeftSide() {
        Army army = generator.generate(gameTypes(), 1500);

        Set<String> cells = new HashSet<>();
        Set<String> names = new HashSet<>();
        for (Unit unit : army.getUnits()) {
            assertTrue(unit.getxCoordinate() >= 0 && unit.getxCoordinate() <= 2);
            assertTrue(unit.getyCoordinate() >= 0 && unit.getyCoordinate() <= 20);
            assertTrue(cells.add(unit.getxCoordinate() + ":" + unit.getyCoordinate()), "две единицы на одной клетке");
            assertTrue(names.add(unit.getName()), "повтор имени " + unit.getName());
        }
    }

    @Test
    void neverMoreThanElevenOfOneType() {
        Army army = generator.generate(gameTypes(), 100_000);

        assertEquals(Map.of("Knight", 11L, "Swordsman", 11L, "Pikeman", 11L, "Archer", 11L), countByType(army));
        assertEquals(11 * (50 + 40 + 30 + 20), army.getPoints());
    }

    @Test
    void smallBudget() {
        assertEquals(Map.of("Knight", 2L), countByType(generator.generate(gameTypes(), 100)));
        // на всадника не хватает, остаток добирается более дешёвыми
        assertEquals(Map.of("Knight", 1L, "Swordsman", 1L), countByType(generator.generate(gameTypes(), 90)));
        assertTrue(generator.generate(gameTypes(), 0).getUnits().isEmpty());
    }

    @Test
    void costNeverExceedsMaxPoints() {
        for (int points = 0; points <= 1600; points += 7) {
            Army army = generator.generate(gameTypes(), points);
            int sum = army.getUnits().stream().mapToInt(Unit::getCost).sum();
            assertTrue(sum <= points);
            assertEquals(sum, army.getPoints());
        }
    }
}
