package model.mainstory.thepast;

import model.Model;
import model.journal.JournalEntry;
import model.journal.PartSevenStoryPart;
import model.mainstory.MainStory;
import model.quests.HostageNegotiationQuest;
import model.states.DailyEventState;

public class MeetWithResistanceLeaderInCityBEvent extends DailyEventState {
    private final PartSevenStoryPart storyPart;

    public MeetWithResistanceLeaderInCityBEvent(Model model, PartSevenStoryPart partSevenStoryPart) {
        super(model);
        this.storyPart = partSevenStoryPart;
    }

    @Override
    protected void doEvent(Model model) {
        println("TODO: Meet with resistance leader. He offers quest.");
        model.getParty().getQuestHandler().offerQuest(model, MainStory.getQuest(HostageNegotiationQuest.QUEST_NAME));
        JournalEntry.printJournalUpdateMessage(model);
    }
}
