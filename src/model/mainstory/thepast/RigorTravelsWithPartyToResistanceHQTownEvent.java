package model.mainstory.thepast;

import model.Model;
import model.journal.PartSevenStoryPart;
import model.states.DailyEventState;
import model.states.GameState;

public class RigorTravelsWithPartyToResistanceHQTownEvent extends DailyEventState {
    private final PartSevenStoryPart storyPart;

    public RigorTravelsWithPartyToResistanceHQTownEvent(Model model, PartSevenStoryPart partSeven) {
        super(model);
        this.storyPart = partSeven;
    }

    @Override
    protected void doEvent(Model model) {
        showExplicitPortrait(model, storyPart.getRigorAppearance(), "Rigor");
        portraitSay("Victory! Victory! The city is ours!");
        leaderSay("Congratulations Rigor. You fought well.");
        portraitSay("You are too modest. Without you we would still be entrenched in the streets.");
        println("Rigor slaps your shoulder and beams at you.");
        model.getLog().waitForAnimationToFinish();
        portraitSay("Your arrival may have been just the break the Resistance has been needing.");
        leaderSay("Don't get your hopes up. " + imOrWereCap() + " not here to stay permanently. " +
                "You promised to introduce " + meOrUs() + " to the leader of the Resistance?");
        portraitSay("Yes of course. For that however, we must leave " +
                PartSevenStoryPart.getCityA(model).getName() + ".");
        leaderSay("Oh. And where may we be going?");
        portraitSay("Back to headquarters. It's in " + PartSevenStoryPart.getCityB(model).getPlaceName() + ".");
        leaderSay("I understand. " + iOrWeCap() + " may have some things to wrap up here first.");
        portraitSay("That's perfectly alright. I'll join you once you leave the city.");
    }

}
