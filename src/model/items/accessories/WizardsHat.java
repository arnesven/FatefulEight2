package model.items.accessories;

import model.classes.Skill;
import model.items.Item;
import util.MyPair;
import view.MyColors;
import view.sprites.ItemSprite;
import view.sprites.Sprite;

import java.util.List;

public class WizardsHat extends PointyHat {
     private static final Sprite SPRITE = new ItemSprite(5, 8,
             MyColors.BLUE, MyColors.DARK_BLUE, MyColors.DARK_BLUE);

    public WizardsHat() {
        super("Wizard's Hat");
    }

    @Override
    public List<MyPair<Skill, Integer>> getSkillBonuses() {
        return List.of(new MyPair<>(Skill.MagicBlue, 1));
    }

    @Override
    protected Sprite getSprite() {
        return SPRITE;
    }

    @Override
    public Item copy() {
        return new WizardsHat();
    }
}
