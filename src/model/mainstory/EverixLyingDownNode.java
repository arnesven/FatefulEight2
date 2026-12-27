package model.mainstory;

import model.Model;
import model.characters.appearance.CharacterAppearance;
import model.classes.Classes;
import model.journal.InitialStoryPart;
import model.states.GameState;
import model.states.dailyaction.AdvancedDailyActionState;
import model.states.dailyaction.DailyActionNode;
import view.sprites.Sprite;

import java.awt.*;

public class EverixLyingDownNode extends DailyActionNode {
    private final Sprite sprite;

    public EverixLyingDownNode(Model model) {
        super("Check on Everix");
        CharacterAppearance app = InitialStoryPart.getEverixAppearance(model);
        this.sprite = Classes.DRU.getAvatar(app.getRace(), app).getDead();
    }

    @Override
    public GameState getDailyAction(Model model, AdvancedDailyActionState state) {
        return new CheckOnEverixEvent(model);
    }

    @Override
    public Sprite getBackgroundSprite() {
        return sprite;
    }

    @Override
    public void drawYourself(Model model, Point p) {
        Point p2 = new Point(p.x, p.y - 2);
        model.getScreenHandler().register(sprite.getName(), p2, sprite);
    }

    @Override
    public Point getCursorShift() {
        return new Point(0, -4);
    }

    @Override
    public boolean canBeDoneRightNow(AdvancedDailyActionState state, Model model) {
        return true;
    }

    @Override
    public void setTimeOfDay(Model model, AdvancedDailyActionState state) {}

    private static class CheckOnEverixEvent extends GameState {
        public CheckOnEverixEvent(Model model) {
            super(model);
        }

        @Override
        public GameState run(Model model) {
            leaderSay("Still unconscious... Everix, what happened to you?");
            model.getLog().waitForAnimationToFinish();
            return null;
        }
    }
}
