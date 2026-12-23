package model.enemies.behaviors;

import model.enemies.Enemy;

public class OpportunityAttackBehavior extends MeleeAttackBehavior {
    @Override
    public boolean isCriticalHit() {
        return false;
    }

    @Override
    public int calculateDamage(Enemy enemy, boolean isRanged) {
        return Math.max(1, super.calculateDamage(enemy, isRanged) / 2);
    }
}
