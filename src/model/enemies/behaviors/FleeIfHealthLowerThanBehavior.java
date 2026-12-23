package model.enemies.behaviors;

import model.Model;
import model.enemies.Enemy;
import model.states.CombatEvent;

public class FleeIfHealthLowerThanBehavior extends EnemyFleeBehavior {
    private final int threshold;

    public FleeIfHealthLowerThanBehavior(int threshold) {
        this.threshold = threshold;
    }

    @Override
    public boolean doesRetreatFromCombat(Model model, CombatEvent combatEvent, Enemy enemy) {
        if (enemy.getHP() < threshold) {
            combatEvent.printQuote(enemy.getName(), "I yield!");
            return true;
        }
        return false;
    }
}
