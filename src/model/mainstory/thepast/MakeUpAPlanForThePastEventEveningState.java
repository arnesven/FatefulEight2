package model.mainstory.thepast;

import model.Model;
import model.characters.GameCharacter;
import model.journal.JournalEntry;
import model.journal.PartSevenStoryPart;
import model.map.locations.AncientCityLocation;
import model.states.EveningState;
import util.MyLists;
import util.MyRandom;

import java.util.Collections;
import java.util.List;
import java.awt.Point;

public class MakeUpAPlanForThePastEventEveningState extends EveningState {
    private final PartSevenStoryPart partSevenStoryPart;

    public MakeUpAPlanForThePastEventEveningState(PartSevenStoryPart partSevenStoryPart, Model model, boolean freeLodging, boolean freeRations) {
        super(model, freeLodging, freeRations, true);
        this.partSevenStoryPart = partSevenStoryPart;
    }

    @Override
    protected void locationSpecificEvening(Model model) {
        if (model.getParty().size() == 1) {
            leaderSay("So... this is the past...");
            println(model.getParty().getLeader().getFirstName() + " looks around.");
            leaderSay("It doesn't look much different than the future actually. But I'd better come up with a plan if I ever want to get back home.");
            leaderSay("Maybe the Quad knows something about time travel? They may not be the friendliest people, but it's the best lead I've got.");
            leaderSay("And I can't let Arabella roam free either. Who knows what temporal paradoxes may occur if I don't get her before she can get to the Quad.");
            leaderSay("On the other hand, if there are people actively resisting the Quad... maybe they can help me.");
        } else {
            GameCharacter other = model.getParty().getRandomPartyMember(model.getParty().getLeader());
            GameCharacter other2 = other;
            for (GameCharacter gc : model.getParty().getPartyMembers()) {
                if (gc != other && gc != model.getParty().getLeader() &&
                        gc != model.getMainStory().getWillisCharacter() &&
                        gc != model.getMainStory().getCaidCharacter()) {
                    other2 = gc;
                    break;
                }
            }
            partyMemberSay(other, "So... this is the past...");
            println(other.getFirstName() + " looks around.");
            partyMemberSay(other, "It doesn't look much different than the future actually.");
            leaderSay("Yeah. But we'd better come up with a plan if we ever want to get home.");
            partyMemberSay(other2, "Arabella built the machine that transported us back in time. Maybe she knows how to get us back?");
            leaderSay("I don't think so. It appeared the machine was malfunctioning when that happened. I don't think Arabella ever intended it to do that.");
            partyMemberSay(other, "Maybe the Quad knows something about time travel? Aren't they supposed to be some kind of super powerful mages?");
            leaderSay("Perhaps they do. But by the sound of things, they aren't very friendly.");
            partyMemberSay(other, "But what other leads do we have?");
            leaderSay("None really. We'd better get to the capital then, and I've got a feeling that's where Arabella is headed too.");
            partyMemberSay(other2, "I thought you said she couldn't help us get home.");
            leaderSay("No, I don't think she can. But she's an evil sorceress who worships the Quad. She'll probably try to ingratiate " +
                    "herself with them to learn all their magical secrets.");
            GameCharacter caid = model.getMainStory().getCaidCharacter();
            if (model.getParty().getPartyMembers().contains(caid)) {
                partyMemberSay(caid, "We don't want that, trust me. Arabella almost was a very dangerous magic user even before she found the Ancient Stronghold. " +
                        "She made a big mess back in my kingdom.");
                leaderSay("We've got to stop her.");
            } else {
                partyMemberSay(other, "That would be bad for us.");
                leaderSay("For everybody, in the past, in the future or anywhere. We've got to stop her.");
            }
            partyMemberSay(other2, "Wait... why should we care what happens here in the past? As long as we can get home, what does it matter what happens to Arabella?");
            leaderSay("We can't rule out that our actions here in the past will affect what happens in the future.");
            partyMemberSay(other2, "What do you mean?");
            GameCharacter willis = model.getMainStory().getWillisCharacter();
            if (model.getParty().getPartyMembers().contains(willis)) {
                partyMemberSay(willis, "In the book... The Quad was actually overthrown too at some point. " +
                        "That means that those resisting them will actually be successful.");
            } else {
                leaderSay("Do you remember what Willis told us? The Quad was actually overthrown too at some point. That means that " +
                        "those resisting them will actually be successful.");
            }
            partyMemberSay(other2, "And...?");
            leaderSay("And if we throw Arabella into the mix, who knows what's going to happen. Maybe the Quad won't be overthrown.");
            partyMemberSay(other, "Maybe Arabella will manage to usurp the throne herself.");
            partyMemberSay(other2, "And that changes the future?");
            leaderSay("It could. Or perhaps not. I'm not sure. But we can't take the chance that it doesn't.");
            partyMemberSay(other2, "Alright, you've convinced me. But if the capital really is as dangerous as they say, maybe " +
                    "it could be good to find those resistance guys.");
            leaderSay("It probably wont hurt our chances to befriend them.");
            partyMemberSay(other, "I still can't quite wrap my head around this, time travel and all.");
            leaderSay("Let's just try to keep our heads. Okay everybody?");
            List<GameCharacter> everybodyButLeader = MyLists.filter(model.getParty().getPartyMembers(),
                    gc -> gc != model.getParty().getLeader());
            Collections.shuffle(everybodyButLeader);
            String leaderName = model.getParty().getLeader().getFirstName();
            for (GameCharacter gc : everybodyButLeader) {
                partyMemberSay(gc, MyRandom.sample(List.of("Right!", "Understood.",
                        "Of course.", "I agree.", "Sounds good to me.", "Lead on " + leaderName + ".",
                        "Yes.", "Let's get going.", "Yeah.", "Okay.", "Alright.",
                        "Fair enough.", "Fine with me.", "Okay " + leaderName + ".",
                        "Good plan.")));
            }
        }
        AncientCityLocation capital = PartSevenStoryPart.getCapitalCity(model);
        Point p = model.getWorld().getPositionForLocation(capital);
        model.getParty().addDestinationTask(new FindArabellaTask(p));
        JournalEntry.printJournalUpdateMessage(model);
        partSevenStoryPart.progress();
        super.locationSpecificEvening(model);
    }
}
