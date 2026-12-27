package model.mainstory.thepast;

import model.Model;
import model.characters.appearance.AdvancedAppearance;
import model.classes.Classes;
import model.journal.PartSevenStoryPart;
import model.states.GameState;
import model.states.dailyaction.AdvancedDailyActionState;
import model.states.dailyaction.DailyActionNode;
import view.sprites.Animation;
import view.sprites.AvatarSprite;
import view.sprites.Sprite;
import view.subviews.PartyManagementEveningSubView;
import view.subviews.SubView;

import java.awt.*;

public class RigorNode extends DailyActionNode {
    private final AvatarSprite sprite;

    public RigorNode(AdvancedAppearance rigorAppearance) {
        super("Talk to Rigor");
        this.sprite = Classes.CAP.getAvatar(rigorAppearance.getRace(), rigorAppearance);
    }

    @Override
    public GameState getDailyAction(Model model, AdvancedDailyActionState state) {
        return new TalkToRigorNode(model);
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
    public void setTimeOfDay(Model model, AdvancedDailyActionState state) { }

    private class TalkToRigorNode extends GameState {
        public TalkToRigorNode(Model model) {
            super(model);
        }

        @Override
        public GameState run(Model model) {
            leaderSay("You're being awfully secretive about this leader of yours.");
            SubView subView = model.getSubView();
            if (subView instanceof PartyManagementEveningSubView) {
                ((PartyManagementEveningSubView)subView).addCalloutAtNode(RigorNode.this, new Point(0, -1), 60);
            }
            printQuote("Rigor", "The Quadrificus are merciless. We have to work in the shadows.");
            leaderSay("Fair enough.");
            printQuote("Rigor", "Your questions will be answered once we reach " +
                    PartSevenStoryPart.getCityB(model).getPlaceName() + ".");
            model.getLog().waitForAnimationToFinish();
            return null;
        }
    }
}
