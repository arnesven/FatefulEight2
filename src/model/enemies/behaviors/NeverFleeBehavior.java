package model.enemies.behaviors;

import model.Model;
import model.enemies.Enemy;
import model.states.CombatEvent;

public class NeverFleeBehavior extends EnemyFleeBehavior {
    @Override
    public boolean doesRetreatFromCombat(Model model, CombatEvent combatEvent, Enemy enemy) {
        return false;
    }
}
