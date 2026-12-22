package model.enemies;

import model.Model;
import model.combat.loot.CombatLoot;
import model.combat.loot.PersonCombatLoot;
import util.MyRandom;
import view.MyColors;
import view.sprites.PirateEnemySprite;
import view.sprites.Sprite;

public class ResistanceFighterEnemy extends HumanoidEnemy {

    private final Sprite[] SPRITES = new PirateEnemySprite[]{
            new PirateEnemySprite(MyColors.DARK_RED), new PirateEnemySprite(MyColors.DARK_BLUE),
            new PirateEnemySprite(MyColors.DARK_GREEN), new PirateEnemySprite(MyColors.DARK_GRAY)
    };
    private final int colorNum;

    public ResistanceFighterEnemy(char a) {
        super(a, "Resistance Fighter");
        colorNum = MyRandom.randInt(4);

    }

    @Override
    protected Sprite getSprite() {
        return SPRITES[colorNum];
    }

    @Override
    public int getDamage() {
        return 7;
    }

    @Override
    public int getMaxHP() {
        return 16;
    }

    @Override
    public int getSpeed() {
        return 6;
    }

    @Override
    public CombatLoot getLoot(Model model) {
        return new PersonCombatLoot(model);
    }
}
