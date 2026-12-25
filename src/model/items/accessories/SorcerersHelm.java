package model.items.accessories;

import model.classes.Skill;
import model.items.Item;
import model.items.Prevalence;
import util.MyPair;
import view.MyColors;
import view.sprites.ItemSprite;
import view.sprites.Sprite;

import java.util.List;

public class SorcerersHelm extends HeadGearItem {

    private static final Sprite SPRITE = new ItemSprite(6, 8,
            MyColors.TAN, MyColors.DARK_GRAY, MyColors.RED);

    public SorcerersHelm() {
        super("Sorcerer's Helm", 22);
    }

    @Override
    public List<MyPair<Skill, Integer>> getSkillBonuses() {
        return List.of(new MyPair<>(Skill.MagicRed, 1));
    }

    @Override
    public int getAP() {
        return 1;
    }

    @Override
    public int getMP() {
        return 2;
    }

    @Override
    protected Sprite getSprite() {
        return SPRITE;
    }

    @Override
    public Item copy() {
        return new SorcerersHelm();
    }

    @Override
    public Prevalence getPrevalence() {
        return Prevalence.rare;
    }
}
