package model.quests;

import model.Model;
import model.characters.appearance.CharacterAppearance;
import model.journal.PartSevenStoryPart;
import model.map.WorldType;
import util.MyPair;

public abstract class PastMainQuest extends MainQuest {
    public PastMainQuest(String name, String provider, QuestDifficulty difficulty, Reward reward, int moveAfter, String text, String endText) {
        super(name, provider, difficulty, reward, moveAfter, text, endText);
    }

    @Override
    public WorldType getWorldOrigin() {
        return WorldType.thePast;
    }

    public abstract MyPair<CharacterAppearance, String> getQuestGiver(Model model, PartSevenStoryPart partSevenStoryPart);
}
