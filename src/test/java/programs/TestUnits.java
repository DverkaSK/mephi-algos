package programs;

import com.battle.heroes.army.Unit;

import java.util.HashMap;

// юниты с характеристиками как в игре
final class TestUnits {

    private TestUnits() {
    }

    static Unit unit(String name, int health, int attack, int x, int y) {
        return new Unit(name, "Swordsman", health, attack, 40, "Close combat",
                new HashMap<>(), new HashMap<>(), x, y);
    }

    static Unit at(int x, int y) {
        return unit("U" + x + "_" + y, 20, 4, x, y);
    }

    static Unit dead(int x, int y) {
        Unit unit = at(x, y);
        unit.setAlive(false);
        return unit;
    }

    static Unit archer() {
        return new Unit("Archer", "Archer", 10, 2, 20, "Ranged combat", new HashMap<>(), new HashMap<>(), 0, 0);
    }

    static Unit pikeman() {
        return new Unit("Pikeman", "Pikeman", 15, 3, 30, "Close combat", new HashMap<>(), new HashMap<>(), 0, 0);
    }

    static Unit swordsman() {
        return new Unit("Swordsman", "Swordsman", 20, 4, 40, "Close combat", new HashMap<>(), new HashMap<>(), 0, 0);
    }

    static Unit knight() {
        return new Unit("Knight", "Knight", 30, 5, 50, "Close combat", new HashMap<>(), new HashMap<>(), 0, 0);
    }
}
