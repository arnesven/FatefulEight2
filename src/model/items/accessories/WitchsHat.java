package model.items.accessories;

import model.classes.Skill;
import model.items.Item;
import util.MyPair;
import view.MyColors;
import view.sprites.ItemSprite;
import view.sprites.Sprite;

import java.util.List;

public class WitchsHat extends PointyHat {
    private static final Sprite SPRITE = new ItemSprite(5, 8,
            MyColors.DARK_GRAY, MyColors.DARK_BROWN, MyColors.GOLD);

    public WitchsHat() {
        super("Witch's Hat");
    }

    @Override
    public List<MyPair<Skill, Integer>> getSkillBonuses() {
        return List.of(new MyPair<>(Skill.MagicBlack, 1));
    }

    @Override
    protected Sprite getSprite() {
        return SPRITE;
    }

    @Override
    public Item copy() {
        return new WitchsHat();
    }
}
