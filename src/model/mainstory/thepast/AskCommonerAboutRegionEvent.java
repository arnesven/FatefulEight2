package model.mainstory.thepast;

import model.Model;
import model.characters.GameCharacter;
import model.characters.appearance.CharacterAppearance;
import model.classes.Classes;
import model.enemies.Enemy;
import model.items.Equipment;
import model.items.weapons.Club;
import model.journal.PartSevenStoryPart;
import model.map.UrbanLocation;
import model.states.events.GeneralInteractionEvent;
import util.MyStrings;
import view.subviews.PortraitSubView;

import java.util.List;

public class AskCommonerAboutRegionEvent extends GeneralInteractionEvent {

    private final PartSevenStoryPart storyPart;
    private GameCharacter commoner;

    public AskCommonerAboutRegionEvent(Model model, PartSevenStoryPart partSevenStoryPart) {
        super(model, "Talk To", 5, false);
        this.storyPart = partSevenStoryPart;
    }

    @Override
    protected boolean doIntroAndContinueWithEvent(Model model) {
        CharacterAppearance app = PortraitSubView.makeRandomPortrait(Classes.None);
        this.commoner = new GameCharacter("Commoner", "", app.getRace(), Classes.None, app,
                new Equipment(new Club()));
        println("The party meets a commoner going about " + hisOrHer(commoner.getGender()) + " day.");
        model.getLog().waitForAnimationToFinish();
        showExplicitPortrait(model, commoner.getAppearance(), commoner.getName());
        return true;
    }

    @Override
    protected boolean doMainEventAndShowDarkDeeds(Model model) {
        leaderSay("Excuse " + meOrUs() + ". " + iOrWeCap() + "'ve gotten a little lost. " +
                "Could you perhaps tell " + meOrUs() + " where we are?");
        UrbanLocation loc = (UrbanLocation) model.getCurrentHex().getLocation();
        portraitSay("Certainly. This is " + loc.getPlaceName() + ".");
        leaderSay(MyStrings.capitalize(loc.getPlaceName()) + "? What kingdom is this?");
        storyPart.askAboutRegion(model, this, getPortraitSubView());
        return false;
    }

    @Override
    protected String getVictimSelfTalk() {
        return "I'm a commoner. I do a little of this and a little of that.";
    }

    @Override
    protected GameCharacter getVictimCharacter(Model model) {
        return commoner;
    }

    @Override
    protected List<Enemy> getVictimCompanions(Model model) {
        return List.of();
    }

    @Override
    protected ProvokedStrategy getProvokedStrategy() {
        return ProvokedStrategy.ALWAYS_ESCAPE;
    }
}
