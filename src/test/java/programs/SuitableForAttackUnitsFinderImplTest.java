package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static programs.TestUnits.at;
import static programs.TestUnits.dead;

class SuitableForAttackUnitsFinderImplTest {

    private final SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();

    @Test
    void computerArmyIsAttackedFromTheRight() {
        // армия компьютера: x = 0..2, атакуют справа, передний столбец x = 2
        Unit back = at(0, 5);      // закрыт юнитом (1, 5)
        Unit middle = at(1, 5);    // закрыт юнитом (2, 5)
        Unit front = at(2, 5);
        Unit lonely = at(0, 9);    // перед ним пусто
        List<List<Unit>> rows = List.of(List.of(back, lonely), List.of(middle), List.of(front));

        List<Unit> result = finder.getSuitableUnits(rows, true);

        assertEquals(List.of(lonely, front), result);
    }

    @Test
    void playerArmyIsAttackedFromTheLeft() {
        // армия игрока: x = 24..26, атакуют слева, передний столбец x = 24 (индекс 0)
        Unit front = at(24, 3);
        Unit middle = at(25, 3);   // закрыт (24, 3)
        Unit back = at(26, 3);     // закрыт (25, 3)
        Unit open = at(26, 7);
        List<List<Unit>> rows = List.of(List.of(front), List.of(middle), List.of(back, open));

        List<Unit> result = finder.getSuitableUnits(rows, false);

        assertEquals(List.of(front, open), result);
    }

    @Test
    void deadUnitsAreNotTargetsAndDoNotCover() {
        Unit deadFront = dead(2, 4);
        Unit behindDead = at(1, 4);
        List<List<Unit>> rows = List.of(List.of(), List.of(behindDead), List.of(deadFront));

        assertEquals(List.of(behindDead), finder.getSuitableUnits(rows, true));
    }

    @Test
    void emptyArmyGivesEmptyList() {
        assertTrue(finder.getSuitableUnits(List.of(List.of(), List.of(), List.of()), true).isEmpty());
        assertTrue(finder.getSuitableUnits(List.of(List.of(), List.of(), List.of()), false).isEmpty());
    }

    @Test
    void resultCanBeShuffledLikeTheGameDoes() {
        List<Unit> result = finder.getSuitableUnits(List.of(List.of(at(0, 0)), List.of(), List.of(at(2, 1))), true);

        Collections.shuffle(result);

        assertEquals(2, result.size());
    }

    @Test
    void onlyFrontColumnWhenEverythingIsCovered() {
        List<List<Unit>> rows = List.of(
                List.of(at(0, 0), at(0, 1)),
                List.of(at(1, 0), at(1, 1)),
                List.of(at(2, 0), at(2, 1)));

        List<Unit> result = finder.getSuitableUnits(rows, true);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(u -> u.getxCoordinate() == 2));
    }
}
