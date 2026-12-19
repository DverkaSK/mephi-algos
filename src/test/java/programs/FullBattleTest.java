package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.Program;
import com.battle.heroes.army.programs.computer.ComputerArcherProgram;
import com.battle.heroes.army.programs.computer.ComputerKnightProgram;
import com.battle.heroes.army.programs.computer.ComputerPikemanProgram;
import com.battle.heroes.army.programs.computer.ComputerSwordsmanProgram;
import com.battle.heroes.army.programs.user.UserArcherProgram;
import com.battle.heroes.army.programs.user.UserKnightProgram;
import com.battle.heroes.army.programs.user.UserPikemanProgram;
import com.battle.heroes.army.programs.user.UserSwordsmanProgram;
import com.battle.heroes.util.GameSpeedUtil;
import org.junit.jupiter.api.RepeatedTest;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

// бой целиком на настоящих программах юнитов из библиотеки игры, как после "Начать бой"
class FullBattleTest {

    private final GameSpeedUtil noDelay = new GameSpeedUtil(0);
    private final SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
    private final UnitTargetPathFinderImpl pathFinder = new UnitTargetPathFinderImpl();

    @RepeatedTest(20)
    void generatedArmiesFightUntilOneIsDead() throws Exception {
        List<Unit> types = List.of(TestUnits.swordsman(), TestUnits.pikeman(), TestUnits.archer(), TestUnits.knight());
        Army computer = new GeneratePresetImpl().generate(types, 1500);
        Army player = new GeneratePresetImpl().generate(types, 1500);
        // армию игрока переносим направо, на x = 24..26, передним столбцом к противнику
        for (Unit unit : player.getUnits()) {
            unit.setxCoordinate(26 - unit.getxCoordinate());
        }

        for (Unit unit : computer.getUnits()) {
            unit.setProgram(computerProgram(unit, computer, player));
        }
        for (Unit unit : player.getUnits()) {
            unit.setProgram(userProgram(unit, player, computer));
        }

        SimulateBattleImpl simulator = new SimulateBattleImpl();
        Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(simulator, (PrintBattleLog) (unit, target) -> { });

        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> simulator.simulate(player, computer));

        boolean playerAlive = player.getUnits().stream().anyMatch(Unit::isAlive);
        boolean computerAlive = computer.getUnits().stream().anyMatch(Unit::isAlive);
        assertTrue(playerAlive != computerAlive);
    }

    private Program computerProgram(Unit unit, Army ally, Army enemy) {
        return switch (unit.getUnitType()) {
            case "Archer" -> new ComputerArcherProgram(unit, ally, enemy, noDelay);
            case "Knight" -> new ComputerKnightProgram(unit, ally, enemy, noDelay, finder, pathFinder);
            case "Pikeman" -> new ComputerPikemanProgram(unit, ally, enemy, noDelay, finder, pathFinder);
            default -> new ComputerSwordsmanProgram(unit, ally, enemy, noDelay, finder, pathFinder);
        };
    }

    private Program userProgram(Unit unit, Army ally, Army enemy) {
        return switch (unit.getUnitType()) {
            case "Archer" -> new UserArcherProgram(unit, ally, enemy, noDelay);
            case "Knight" -> new UserKnightProgram(unit, ally, enemy, noDelay, finder, pathFinder);
            case "Pikeman" -> new UserPikemanProgram(unit, ally, enemy, noDelay, finder, pathFinder);
            default -> new UserSwordsmanProgram(unit, ally, enemy, noDelay, finder, pathFinder);
        };
    }
}
