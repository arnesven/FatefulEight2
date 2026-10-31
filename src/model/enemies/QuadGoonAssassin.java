package model.enemies;

import model.enemies.behaviors.IncreasedCriticalMeleeAttackBehavior;
import model.races.Race;
import view.MyColors;
import view.sprites.LoopingSprite;
import view.sprites.Sprite;

public class QuadGoonAssassin extends QuadGoonEnemy {
    private final QuadGoonAssassinSprite sprite;

    public QuadGoonAssassin(char a) {
        super(a, "Assassin", new IncreasedCriticalMeleeAttackBehavior(2));
        this.sprite = new QuadGoonAssassinSprite(Race.randomRace().getColor());
    }

    @Override
    protected Sprite getSprite() {
        return sprite;
    }

    @Override
    public int getDamage() {
        return 8;
    }

    @Override
    public int getMaxHP() {
        return 14;
    }

    @Override
    public int getSpeed() {
        return 7;
    }

    private static class QuadGoonAssassinSprite extends LoopingSprite {
        public QuadGoonAssassinSprite(MyColors skinColor) {
            super("assassin", "enemies.png", 0x94, 32, 32);
            setColor1(MyColors.BLACK);
            setColor2(MyColors.DARK_PURPLE);
            setColor3(skinColor);
            setColor4(MyColors.DARK_PURPLE);
            setFrames(4);
        }
    }
}
