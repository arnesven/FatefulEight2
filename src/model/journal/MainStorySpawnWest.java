package model.journal;

import model.Model;
import model.characters.GameCharacter;
import model.characters.PersonalityTrait;
import model.characters.appearance.AdvancedAppearance;
import model.classes.CharacterClass;
import model.classes.Classes;
import model.classes.special.PirateClass;
import model.items.Equipment;
import model.items.clothing.LeatherTunic;
import model.items.weapons.Cutlass;
import model.items.weapons.Pistol;
import model.mainstory.*;
import model.mainstory.pirates.GainSupportOfPiratesTask;
import model.mainstory.pirates.PotentialMutineer;
import model.map.*;
import model.map.locations.*;
import model.races.Race;
import util.MyLists;
import util.MyPair;
import util.MyRandom;
import view.MyColors;
import view.subviews.PortraitSubView;

import java.util.*;
import java.awt.*;
import java.util.List;

public class MainStorySpawnWest extends MainStorySpawnLocation {

    private static final List<String[]> ALL_PIRATE_NAMES = List.of(
            new String[]{"Avery", "Alex", "August"},
            new String[]{"Bailey", "Blake", "Brook"},
            new String[]{"Cameron", "Carter", "Charlie"},
            new String[]{"Devon", "Drew", "Dana"},
            new String[]{"Emerson", "Ellis", "Elliot"},
            new String[]{"Finley", "Flynn", "Fallon"},
            new String[]{"Gray", "Gabriel", "Gale"},
            new String[]{"Harley", "Harper", "Hayden"});

    private final List<PotentialMutineer> potentialMutineers;
    private final PotentialMutineer realMutineer;
    private AdvancedAppearance arabella = new DarkElfArabellaAppearance();

    public MainStorySpawnWest() {
        super(new LittleErindeTown().getName(),
              new SunblazeCastle().getName(),
              new Point(22, 21),
              new AckervilleTown().getName(),
              WorldBuilder.EXPAND_WEST,
              new Point(11, 25),
              new Point(19, 27),
              "Pirates",
               WorldBuilder.PIRATE_HAVEN_LOCATION,
               new MainStoryPastData(new Point(15, 12), new Point(0, 14),
                       TombLocation.CATRIONA_TOMB, RuinsLocation.ZAND_RUINS, TombLocation.MIRON_TOMB,
                       new Point(7, 4),
                       new Point(2, 12),
                       new Point(18, 11),
                       new Point(19, 3),
                       new Point(16, 12)));
        this.potentialMutineers = makePotentialMutineers();
        this.realMutineer = MyRandom.sample(potentialMutineers);
    }

    @Override
    public GainSupportOfRemotePeopleTask makeRemotePeopleSupportTask(Model model) {
        return new GainSupportOfPiratesTask(model);
    }

    @Override
    public List<GainSupportOfNeighborKingdomTask> makeNeighborKingdomTasks(Model model) {
        String castle1 = new ArdhCastle().getName();
        String castle2 = new BogdownCastle().getName();
        GainSupportOfNeighborKingdomTask task1 = new GainSupportOfNeighborKingdomByFightingKingdomTask(castle1,
                model.getWorld().getPositionForLocation(model.getWorld().getLocationByName(castle1)), getCastle(), castle2, new Point(25, 25));
        GainSupportOfNeighborKingdomByFightingOrcsTask task2 = new GainSupportOfNeighborKingdomByFightingOrcsTask(castle2,
                model.getWorld().getPositionForLocation(model.getWorld().getLocationByName(castle2)), getCastle(), castle1, new Point(11, 12));
        return List.of(task1, task2);
    }

    @Override
    protected void addPastRoads(World w) {
        addRoads(w, List.of( // From ruins of Elle to Sorrow
                new MyPair<>(new Point(16, 12), Direction.NORTH),
                new MyPair<>(new Point(16, 11), Direction.SOUTH | Direction.NORTH_EAST | Direction.NORTH_WEST),
                new MyPair<>(new Point(17, 11), Direction.SOUTH_WEST | Direction.SOUTH_EAST),
                new MyPair<>(new Point(18, 11), Direction.SOUTH_EAST)
        ));


        addRoads(w, List.of( // From crossroads to City of Zand
            new MyPair<>(new Point(15, 11), Direction.SOUTH_EAST | Direction.NORTH_WEST)
        ));
    }

    @Override
    protected void addPastFishingVillages(World w) {

    }

    @Override
    public AdvancedAppearance getArabellaAppearance() {
        return arabella;
    }

    private List<PotentialMutineer> makePotentialMutineers() {
        List<String> names = MyLists.transform(ALL_PIRATE_NAMES, arr -> arr[MyRandom.randInt(arr.length)]);
        Collections.shuffle(names);

        List<Race> races = new ArrayList<>(List.of(Race.HIGH_ELF, Race.DARK_ELF, Race.WOOD_ELF,
                Race.HALF_ORC, Race.HALFLING, Race.DWARF, Race.NORTHERN_HUMAN, Race.SOUTHERN_HUMAN));
        Collections.shuffle(races);

        List<MyColors> colorList = new ArrayList<>(List.of(MyColors.DARK_RED, MyColors.DARK_GREEN, MyColors.ORANGE,
                MyColors.RED, MyColors.DARK_BLUE, MyColors.CYAN, MyColors.PURPLE, MyColors.GOLD));

        List<PersonalityTrait> traits = new ArrayList<>(PotentialMutineer.PERSONALITIES);
        Collections.shuffle(traits);

        List<Boolean> everyOther = List.of(true, true, true, true, false, false, false, false);

        List<Boolean> femaleBody = new ArrayList<>(everyOther);
        Collections.shuffle(femaleBody);

        List<Boolean> likesRum = new ArrayList<>(everyOther);
        Collections.shuffle(likesRum);

        List<Boolean> usesPistol = new ArrayList<>(everyOther);
        Collections.shuffle(usesPistol);

        List<PotentialMutineer> list = new ArrayList<>();
        int transIndex = MyRandom.randInt(names.size());
        for (int i = 0; i < names.size(); ++i) {
            CharacterClass cls = new PirateClass(colorList.get(i));
            AdvancedAppearance app = PortraitSubView.makeRandomPortrait(cls, races.get(i), femaleBody.get(i));
            GameCharacter chara = new GameCharacter(names.get(i), "", races.get(i),
                    cls, app,
                    new Equipment(usesPistol.get(i) ? new Pistol() : new Cutlass(), new LeatherTunic(), null));
            list.add(new PotentialMutineer(chara, traits.get(i % traits.size()), i == transIndex, likesRum.get(i),
                    MyRandom.rollD6() == 1));
        }
        list.sort(Comparator.comparing(PotentialMutineer::getName));
        return list;
    }

    public List<PotentialMutineer> getPotentialMutineers() {
        return potentialMutineers;
    }

    public PotentialMutineer getRealMutineer() {
        return realMutineer;
    }
}
