package model.mainstory.thepast;

import model.Model;
import model.journal.JournalEntry;
import model.mainstory.MainStory;
import model.quests.HostageNegotiationQuest;
import model.states.DailyEventState;

public class MeetWithResistanceLeaderInCityBEvent extends DailyEventState {
    public MeetWithResistanceLeaderInCityBEvent(Model model) {
        super(model);
    }

    @Override
    protected void doEvent(Model model) {
        println("TODO: Meet with resistance leader. He offers quest.");
        model.getParty().getQuestHandler().offerQuest(model, MainStory.getQuest(HostageNegotiationQuest.QUEST_NAME));
        JournalEntry.printJournalUpdateMessage(model);
    }
}
