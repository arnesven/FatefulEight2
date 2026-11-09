package model.quests;

import model.Model;
import model.characters.appearance.CharacterAppearance;
import model.journal.PartSevenStoryPart;
import model.map.WorldType;
import util.MyPair;
import view.MyColors;
import view.sprites.Sprite;
import view.sprites.Sprite32x32;
import view.widget.QuestBackground;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public abstract class PastMainQuest extends MainQuest {

    public PastMainQuest(String name, String provider, QuestDifficulty difficulty, Reward reward, int moveAfter, String text, String endText) {
        super(name, provider, difficulty, reward, moveAfter, text, endText);
    }

    @Override
    public WorldType getWorldOrigin() {
        return WorldType.thePast;
    }

    public abstract MyPair<CharacterAppearance, String> getQuestGiver(Model model, PartSevenStoryPart partSevenStoryPart);

    protected static List<QuestBackground> makeTopRowBackground() {
        List<QuestBackground> result = new ArrayList<>();
        Sprite bldgLower = new Sprite32x32("bldglower", "past_foreground.png", 0x13,
                MyColors.BLACK, MyColors.BEIGE, MyColors.DARK_GRAY, MyColors.GRAY);

        for (int i = 0; i < 8; ++i) {
            result.add(new QuestBackground(new Point(i, 0), bldgLower));
        }
        return result;
    }
}
