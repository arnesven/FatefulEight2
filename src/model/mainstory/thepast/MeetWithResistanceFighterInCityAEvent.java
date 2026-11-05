package model.mainstory.thepast;

import model.Model;
import model.journal.JournalEntry;
import model.mainstory.MainStory;
import model.quests.GangWarsQuest;
import model.states.DailyEventState;

public class MeetWithResistanceFighterInCityAEvent extends DailyEventState {
    public MeetWithResistanceFighterInCityAEvent(Model model) {
        super(model);
    }

    @Override
    protected void doEvent(Model model) {
        println("TODO: Meet with resistance fighter. He offers quest.");
        model.getParty().getQuestHandler().offerQuest(model, MainStory.getQuest(GangWarsQuest.QUEST_NAME));
        JournalEntry.printJournalUpdateMessage(model);
    }
}
