package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.stream.Collectors;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    private static final Comparator<Unit> BY_ATTACK_DESC =
            Comparator.comparingInt(Unit::getBaseAttack).reversed();

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        while (hasAlive(playerArmy) && hasAlive(computerArmy)) {
            playRound(playerArmy, computerArmy);
        }
    }

    private void playRound(Army playerArmy, Army computerArmy) throws InterruptedException {
        PriorityQueue<Unit> playerQueue = aliveQueue(playerArmy);
        PriorityQueue<Unit> computerQueue = aliveQueue(computerArmy);

        while (!playerQueue.isEmpty() || !computerQueue.isEmpty()) {
            makeMove(playerQueue);
            makeMove(computerQueue);
        }
    }

    private void makeMove(PriorityQueue<Unit> queue) throws InterruptedException {
        Unit unit = queue.poll();
        while (unit != null && !unit.isAlive()) {
            unit = queue.poll();
        }
        if (unit == null) {
            return;
        }
        Unit target = unit.getProgram().attack();
        printBattleLog.printBattleLog(unit, target);
    }

    private PriorityQueue<Unit> aliveQueue(Army army) {
        return army.getUnits().stream()
                .filter(Unit::isAlive)
                .collect(Collectors.toCollection(() -> new PriorityQueue<>(BY_ATTACK_DESC)));
    }

    private boolean hasAlive(Army army) {
        return army.getUnits().stream().anyMatch(Unit::isAlive);
    }
}
