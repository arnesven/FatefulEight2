package model.enemies.behaviors;

import model.Model;
import model.enemies.Enemy;
import model.states.CombatEvent;
import util.MyRandom;

public class RoutedFleeBehavior extends EnemyFleeBehavior {
    public static final int DEFAULT_ESCAPE_CHANCE = 7;
    private final int fleeChance;

    public RoutedFleeBehavior(int fleeChance) {
        this.fleeChance = fleeChance;
    }

    public RoutedFleeBehavior() {
        this(DEFAULT_ESCAPE_CHANCE);
    }

    @Override
    public boolean doesRetreatFromCombat(Model model, CombatEvent combatEvent, Enemy enemy) {
        if (MyRandom.rollD10() > 10 - fleeChance) {
            combatEvent.println(enemy.getName() + " flees from combat.");
            return true;
        }
        combatEvent.println(enemy.getName() + " attempted to flee the combat, but couldn't get away.");
        return false;
    }
}
