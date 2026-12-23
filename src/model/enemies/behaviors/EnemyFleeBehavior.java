package model.enemies.behaviors;

import model.Model;
import model.enemies.Enemy;
import model.states.CombatEvent;

import java.io.Serializable;

public abstract class EnemyFleeBehavior implements Serializable {
    public abstract boolean doesRetreatFromCombat(Model model, CombatEvent combatEvent, Enemy enemy);
}
