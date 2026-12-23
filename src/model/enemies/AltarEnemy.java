package model.enemies;

import model.GameStatistics;
import model.Model;
import model.characters.GameCharacter;
import model.combat.loot.CombatLoot;
import model.combat.loot.DemonicLoot;
import model.enemies.behaviors.FleeIfHealthLowerThanBehavior;
import model.states.CombatEvent;
import view.MyColors;
import view.sprites.Sprite;
import view.sprites.Sprite32x32;

public abstract class AltarEnemy extends Enemy {

    public AltarEnemy(char a, String name) {
        super(a, name);
        setFleeBehavior(new FleeIfHealthLowerThanBehavior(3));
    }

    @Override
    public CombatLoot getLoot(Model model) {
        return new DemonicLoot(model);
    }

    @Override
    public String getDeathSound() {
        return "daemon_death";
    }

    @Override
    public int getMagicalDamageReduction() {
        return 1;
    }

    @Override
    public void doUponDeath(Model model, CombatEvent combatEvent, GameCharacter killer) {
        super.doUponDeath(model, combatEvent, killer);
        GameStatistics.incrementDemonsKilled();
    }
}
