package model.quests;

import model.map.WorldType;

public abstract class PastMainQuest extends MainQuest {
    public PastMainQuest(String name, String provider, QuestDifficulty difficulty, Reward reward, int moveAfter, String text, String endText) {
        super(name, provider, difficulty, reward, moveAfter, text, endText);
    }

    @Override
    public WorldType getWorldOrigin() {
        return WorldType.thePast;
    }
}
