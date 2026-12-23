package model.enemies.behaviors;

import model.Model;
import model.enemies.Enemy;
import model.states.CombatEvent;

public class FleeAtFirstBloodBehavior extends EnemyFleeBehavior {

    @Override
    public boolean doesRetreatFromCombat(Model model, CombatEvent combatEvent, Enemy enemy) {
        if (enemy.getHP() < enemy.getMaxHP() && !enemy.isDead()) {
            combatEvent.println(enemy.getName() + " flees from combat!");
            return true;
        }
        return false;
    }
}
