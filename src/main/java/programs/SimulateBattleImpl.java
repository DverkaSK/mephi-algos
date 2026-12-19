package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.Comparator;
import java.util.PriorityQueue;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog; // Позволяет логировать. Использовать после каждой атаки юнита

    private static final Comparator<Unit> BY_ATTACK_DESC =
            Comparator.comparingInt(Unit::getBaseAttack).reversed();

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        while (hasAlive(playerArmy) && hasAlive(computerArmy)) {
            playRound(playerArmy, computerArmy);
        }
    }

    /*
     * Раунд: у каждой армии своя очередь по убыванию атаки, армии ходят по очереди.
     * Если у одной армии ходить больше некому, другая доходит свои ходы до конца.
     * Раунд кончается, когда походили все, кто дожил до своего хода.
     */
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
        // погибшие до своего хода выбывают из очереди и не ходят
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
        PriorityQueue<Unit> queue = new PriorityQueue<>(BY_ATTACK_DESC);
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                queue.add(unit);
            }
        }
        return queue;
    }

    private boolean hasAlive(Army army) {
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                return true;
            }
        }
        return false;
    }
}
