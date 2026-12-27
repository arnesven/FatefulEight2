package model.mainstory;

import model.Model;
import model.characters.appearance.CharacterAppearance;
import model.classes.Classes;
import model.journal.InitialStoryPart;
import model.mainstory.thepast.RigorNode;
import model.states.GameState;
import model.states.dailyaction.AdvancedDailyActionState;
import model.states.dailyaction.DailyActionNode;
import view.sprites.Animation;
import view.sprites.Sprite;
import view.subviews.PartyManagementEveningSubView;
import view.subviews.SubView;

import java.awt.*;

public class EverixStandingUpNode extends DailyActionNode {
    private final Sprite sprite;

    public EverixStandingUpNode(Model model) {
        super("Talk to Everix");
        CharacterAppearance app = InitialStoryPart.getEverixAppearance(model);
        this.sprite = Classes.DRU.getAvatar(app.getRace(), app);
    }

    @Override
    public GameState getDailyAction(Model model, AdvancedDailyActionState state) {
        return new TalkToEverixState(model);
    }

    @Override
    public Sprite getBackgroundSprite() {
        return sprite;
    }

    @Override
    public void drawYourself(Model model, Point p) {
        if (sprite instanceof Animation anisp) {
            anisp.synch();
        }
        Point p2 = new Point(p.x, p.y - 2);
        model.getScreenHandler().register(sprite.getName(), p2, sprite);
    }

    @Override
    public Point getCursorShift() {
        return new Point(0, -6);
    }

    @Override
    public boolean canBeDoneRightNow(AdvancedDailyActionState state, Model model) {
        return true;
    }

    @Override
    public void setTimeOfDay(Model model, AdvancedDailyActionState state) {}

    private class TalkToEverixState extends GameState {
        public TalkToEverixState(Model model) {
            super(model);
        }

        @Override
        public GameState run(Model model) {
            leaderSay("Are you going to be okay?");
            SubView subView = model.getSubView();
            if (subView instanceof PartyManagementEveningSubView) {
                ((PartyManagementEveningSubView)subView).addCalloutAtNode(EverixStandingUpNode.this, new Point(0, -1), 60);
            }
            printQuote("Everix", "Yes. Let's just get to the Witch as soon as we can.");
            leaderSay("We're on our way.");
            return null;
        }
    }
}
