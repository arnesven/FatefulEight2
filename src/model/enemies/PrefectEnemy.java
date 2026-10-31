package model.enemies;

import model.Model;
import model.combat.loot.CombatLoot;
import model.combat.loot.PersonCombatLoot;
import model.races.Race;
import view.MyColors;
import view.sprites.LoopingSprite;
import view.sprites.Sprite;

public class PrefectEnemy extends HumanoidEnemy {
    private final Sprite sprite;

    public PrefectEnemy(char a) {
        super(a, "Prefect");
        this.sprite = new PrefectEnemySprite();
    }

    @Override
    protected Sprite getSprite() {
        return sprite;
    }

    @Override
    public int getDamage() {
        return 6;
    }

    @Override
    public CombatLoot getLoot(Model model) {
        return new PersonCombatLoot(model);
    }

    @Override
    public int getMaxHP() {
        return 18;
    }

    @Override
    public int getSpeed() {
        return 3;
    }

    private static class PrefectEnemySprite extends LoopingSprite {
        public PrefectEnemySprite() {
            super("vampire", "enemies.png", 0x1C, 32, 32);
            setColor1(MyColors.BLACK);
            setColor2(MyColors.GRAY);
            setColor3(Race.NORTHERN_HUMAN.getColor());
            setColor4(MyColors.PURPLE);
            setFrames(4);
        }
    }
}
