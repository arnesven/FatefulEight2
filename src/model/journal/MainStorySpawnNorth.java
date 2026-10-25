package model.journal;

import model.Model;
import model.characters.appearance.AdvancedAppearance;
import model.mainstory.*;
import model.mainstory.vikings.GainSupportOfVikingsTask;
import model.map.*;
import model.map.locations.*;
import util.MyPair;

import java.awt.*;
import java.util.List;

public class MainStorySpawnNorth extends MainStorySpawnLocation {
    private AdvancedAppearance arabella = new DarkElfArabellaAppearance();;

    public MainStorySpawnNorth() {
        super(new EbonshireTown().getName(),
              new BogdownCastle().getName(),
              new Point(19, 18),
              new EastDurhamTown().getName(),
              WorldBuilder.EXPAND_NORTH,
              new Point(17, 10),
              new Point(18, 14),
                "Vikings",
                WorldBuilder.VIKING_VILLAGE_LOCATION,
                new MainStoryPastData(new Point(1, 8), new Point(14, 4),
                        TombLocation.HAARFAGRE_TOMB, RuinsLocation.URH_RUINS, RuinsLocation.GROND_RUINS,
                new Point(0, 0),
                new Point(1, 13),
                new Point(17, 13),
                new Point(18, 2),
                new Point(1, 9)));
    }

    @Override
    public GainSupportOfRemotePeopleTask makeRemotePeopleSupportTask(Model model) {
        return new GainSupportOfVikingsTask(model);
    }

    @Override
    public List<GainSupportOfNeighborKingdomTask> makeNeighborKingdomTasks(Model model) {
        String castle1 = new SunblazeCastle().getName();
        String castle2 = new ArkvaleCastle().getName();
        GainSupportOfNeighborKingdomTask task1 = new GainSupportOfNeighborKingdomByFightingKingdomTask(castle1,
                model.getWorld().getPositionForLocation(model.getWorld().getLocationByName(castle1)), getCastle(), castle2, new Point(15, 19));
        GainSupportOfNeighborKingdomByFightingOrcsTask task2 = new GainSupportOfNeighborKingdomByFightingOrcsTask(castle2,
                model.getWorld().getPositionForLocation(model.getWorld().getLocationByName(castle2)), getCastle(), castle1, new Point(36, 8));
        return List.of(task1, task2);
    }

    @Override
    public AdvancedAppearance getArabellaAppearance() {
        return arabella;
    }

    @Override
    protected void addPastFishingVillages(World w) {

    }

    @Override
    protected void addPastRoads(World w) {
        // ROAD FROM ENTRY POINT TO CITY OF URH.
        addRoads(w, List.of(
                new MyPair<>(new Point(1, 9), Direction.NORTH),
                new MyPair<>(new Point(1, 8), Direction.SOUTH | Direction.NORTH_EAST),
                new MyPair<>(new Point(2, 7), Direction.SOUTH_WEST | Direction.NORTH_WEST | Direction.NORTH_EAST),
                new MyPair<>(new Point(3, 7), Direction.SOUTH_WEST | Direction.SOUTH_EAST),
                new MyPair<>(new Point(4, 7), Direction.NORTH_WEST | Direction.SOUTH_EAST),
                new MyPair<>(new Point(5, 8), Direction.NORTH_WEST | Direction.SOUTH)));
    }
}
