package model.map;

import model.Model;
import model.states.DailyEventState;
import model.states.events.*;
import util.MyRandom;
import view.combat.CombatTheme;
import view.combat.TundraNightCombatTheme;
import view.subviews.SubView;
import view.subviews.ImageSubView;
import view.MyColors;
import view.combat.TundraCombatTheme;

import java.awt.*;
import java.util.List;

public class TundraHex extends WorldHex {

    private static SubView subView = new ImageSubView("thetundra", "THE TUNDRA", "You are surrounded by a frozen landscape.", true);

    public TundraHex(int roads, int rivers, HexLocation location, int worldState) {
        super(MyColors.WHITE, roads, rivers, location, worldState);
    }

    @Override
    public CombatTheme getNightTimeCombatTheme() {
        return new TundraNightCombatTheme();
    }

    @Override
    public String getTerrainName() {
        return "tundra";
    }

    @Override
    protected SubView getSubView(Model model) {
        return subView;
    }

    @Override
    public DailyEventState generateTerrainSpecificEvent(Model model) {
        int roll = MyRandom.rollD10();
        Point position = model.getWorld().getPositionForHex(this);
        if (position.y < 10 && MyRandom.randInt(3) == 0) {
            return new TundraMonsterEvent(model);
        }
        if (roll == 2) {
            return new DogEvent(model);
        } else if (3 <= roll && roll <= 4 && getLocation() instanceof MountainLocation) {
            return MountainHex.generateMountainEvent(model);
        } else if (5 <= roll) {
            return MyRandom.sample(List.of(
                    new ChestEvent(model),
                    new SnowyBeastEvent(model),
                    new BarbarianEvent(model),
                    new DeadBodyEvent(model),
                    new LostEvent(model),
                    new GiantEvent(model),
                    new WoundedAdventurerEvent(model),
                    new HermitEvent(model),
                    new StormEvent(model),
                    new StormEvent(model),
                    new BearEvent(model),
                    new ColdEvent(model),
                    new ColdEvent(model),
                    new RedKnightEvent(model),
                    new MountainWolfEvent(model),
                    new OutpostEvent(model),
                    new AbandonedShackEvent(model),
                    new WitchKingEvent(model),
                    new OrcsBattleEvent(model)
            ));
        }
        return new NoEventState(model);
    }

    @Override
    public DailyEventState generateDogEvent(Model model) {
        return MyRandom.sample(List.of(new ChestEvent(model), new DeadBodyEvent(model), new OutpostEvent(model)));
    }

    @Override
    public CombatTheme getCombatTheme() {
        return new TundraCombatTheme();
    }

    @Override
    public String getTerrainDescription() {
        return "Tundra areas are frozen earth with and snow-swept landscape. Vegetation is sparse, with small bushes " +
                "being prevalent rather than trees. Tundras are inherently dangerous places because of the harsh climate but " +
                "also because of dangerous creatures inhabiting the tundra.";
    }

    @Override
    public ResourcePrevalence getResourcePrevalences() {
        return new ResourcePrevalence(ResourcePrevalence.NON_EXISTENT, ResourcePrevalence.POOR);
    }

    @Override
    public WorldHex makePastSelf(Point oldPosition, Point newPosition) {
        HexLocation pastLocation = makePastLocation();
        if (newPosition.y >= 6) {
            return new PastPlainsHex(getRivers(), getState(), pastLocation);
        } else if ((newPosition.x * 199 + newPosition.y * 53) % 4 == 0 &&
                (pastLocation == null || pastLocation.isDecoration())) {
            return new PastTundraWoodsHex(getRivers(), getState());
        }
        return new PastTundraHex(getRivers(), getState(), pastLocation);
    }
}
