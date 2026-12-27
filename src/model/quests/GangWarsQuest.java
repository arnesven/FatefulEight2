package model.quests;

import control.FatefulEight;
import model.Model;
import model.characters.appearance.CharacterAppearance;
import model.characters.appearance.SilhouetteAppearance;
import model.combat.CombatAdvantage;
import model.enemies.*;
import model.journal.PartSevenStoryPart;
import model.journal.StoryPart;
import model.mainstory.thepast.RigorTravelsWithPartyToResistanceHQTownEvent;
import model.quests.scenes.ArrowlessEdge;
import model.states.GameState;
import model.states.QuestState;
import sound.BackgroundMusic;
import util.MyLists;
import util.MyPair;
import view.MyColors;
import view.combat.AncientCityCombatTheme;
import view.combat.CombatTheme;
import view.sprites.CharSprite;
import view.sprites.Sprite;
import view.sprites.Sprite32x32;
import view.subviews.QuestSubView;
import view.widget.QuestBackground;

import java.awt.*;
import java.util.*;
import java.util.List;

public class GangWarsQuest extends PastMainQuest {
    public static final String QUEST_NAME = "Gang Wars";
    private static final String INTRO_TEXT =
            "You have been recruited by the resistance to turn the tables on the Quad. " +
            "The streets of the city are the battlefield and you must use both brawn and brains to capture " +
            "the five strategically important buildings.";

    private static final String ENDING_TEXT =
            "You have successfully taken control of most of the city. The resistance fighters reward you " +
                    "handsomely and want to discuss how next to proceed in their fight against the Quad.";

    private QuestJunction[][] nodeGrid;

    private static final List<GangWarsStrategicBuilding> STRATEGIC_BUILDINGS = List.of(
        new GangWarsStrategicBuilding("North West", new Point(1, 1), true),
        new GangWarsStrategicBuilding("North East", new Point(7, 2), false),
        new GangWarsStrategicBuilding("South West", new Point(2, 6), true),
        new GangWarsStrategicBuilding("South East", new Point(6, 7), false),
        new GangWarsStrategicBuilding("Center", new Point(4, 3), false)
    );

    private List<GangWarsStrategicJunction> strategicBuildings;
    private List<MovingEnemyGroup> quadForces;
    private List<MovingEnemyGroup> resistanceFighters;
    private List<QuestBackground> decorations;
    private List<QuestBackground> background = makeBackground();
    private int round;


    public GangWarsQuest() {
        super(QUEST_NAME, "", QuestDifficulty.VERY_HARD, new Reward(500), 0,
                INTRO_TEXT, ENDING_TEXT);
    }

    @Override
    public MyPair<CharacterAppearance, String> getQuestGiver(Model model, PartSevenStoryPart partSevenStoryPart) {
        return new MyPair<>(partSevenStoryPart.getRigorAppearance(), "Rigor");
    }

    @Override
    public GameState endOfQuest(Model model, QuestState state, boolean questWasSuccess) {
        GameState toReturn = super.endOfQuest(model, state, questWasSuccess);
        if (questWasSuccess) {
            PartSevenStoryPart partSeven = (PartSevenStoryPart) model.getMainStory().getStoryParts().getLast();
            partSeven.setGangWarsCompleted();
            return new RigorTravelsWithPartyToResistanceHQTownEvent(model, partSeven);
        }
        return toReturn;
    }

    @Override
    public MainQuest copy() {
        return new GangWarsQuest();
    }

    @Override
    public CombatTheme getCombatTheme() {
        return new AncientCityCombatTheme();
    }

    @Override
    public List<QuestBackground> getBackgroundSprites() {
        return background;
    }

    @Override
    protected void resetQuest() {
        super.resetQuest();
        round = 0;
        decorations = new ArrayList<>();
        decorations.add(new QuestBackground(new Point(3, 9), CharSprite.make('2', MyColors.ORANGE)));
        decorations.add(new QuestBackground(new Point(4, 9), CharSprite.make('3', MyColors.PURPLE)));
    }

    @Override
    protected List<QuestScene> buildScenes() {
        return List.of();
    }

    @Override
    protected List<QuestJunction> buildJunctions(List<QuestScene> scenes) {
        nodeGrid = new QuestJunction[8][8];
        strategicBuildings = new ArrayList<>();

        List<QuestJunction> juncs = new ArrayList<>();
        // Build grid
        for (int y = 0; y < nodeGrid[0].length; ++y) {
            for (int x = 0; x < nodeGrid.length; ++x) {
                Point gridPoint = new Point(x, y);
                GangWarsStrategicBuilding stratBldg = getStrategicPosition(gridPoint);
                if (stratBldg != null) {
                    GangWarsStrategicJunction strategic = new GangWarsStrategicJunction(x, y, new ArrayList<>(),
                            stratBldg.getName(), stratBldg.isResistanceControlled());
                    strategicBuildings.add(strategic);
                    nodeGrid[x][y] = strategic;
                } else {
                    nodeGrid[x][y] = new GangWarStreetJunction(x, y, new ArrayList<>());
                }

                juncs.add(nodeGrid[x][y]);
            }
        }

        // Connect nodes in grid
        for (int y = 0; y < nodeGrid[0].length; ++y) {
            for (int x = 0; x < nodeGrid.length; ++x) {
                List<QuestEdge> edges = new ArrayList<>();
                if (y > 0) {
                    edges.add(new ArrowlessEdge(nodeGrid[x][y-1]));
                }
                if (x > 0) {
                    edges.add(new ArrowlessEdge(nodeGrid[x-1][y]));
                }
                if (y < nodeGrid[0].length - 1) {
                    edges.add(new ArrowlessEdge(nodeGrid[x][y+1]));
                }
                if (x < nodeGrid.length - 1) {
                    edges.add(new ArrowlessEdge(nodeGrid[x+1][y]));
                }
                for (QuestEdge edge : edges) {
                    nodeGrid[x][y].connectTo(edge);
                }
            }
        }

        if (FatefulEight.inDebugMode()) {
            nodeGrid[5][7].connectTo(new QuestEdge(getSuccessEndingNode(), QuestEdge.VERTICAL));
        }

        quadForces = new ArrayList<>();
        addQuadGroup(new QuadMovementGroup("Quad Forces", makeQuadGoonGroup(1234),
                List.of(new Point(3, 2), new Point(2, 2), new Point(2, 1), new Point(1, 1))));
        addQuadGroup(new QuadMovementGroup("Quad Forces", makeQuadGoonGroup(4321),
                        List.of(new Point(STRATEGIC_BUILDINGS.get(1).getLocation()))));
        addQuadGroup(new QuadMovementGroup("Quad Forces", makeQuadGoonGroup(333),
                List.of(new Point(STRATEGIC_BUILDINGS.get(3).getLocation()))));

        resistanceFighters = new ArrayList<>();
        addResistanceGroup(new ResistanceMovementGroup("Resistance Fighters",
                makeResistanceFighterGroup(),
                List.of(new Point(2, 6))));

        // So there's an exit
        nodeGrid[1][7].connectTo(new QuestEdge(getFailEndingNode()));

        return juncs;
    }

    private void addResistanceGroup(ResistanceMovementGroup group) {
        resistanceFighters.add(group);
        group.setOnPath(nodeGrid);
    }

    private void addQuadGroup(QuadMovementGroup group) {
        quadForces.add(group);
        group.setOnPath(nodeGrid);
    }

    private List<Enemy> makeResistanceFighterGroup() {
        return new ArrayList<>(List.of(
                new ResistanceFighterEnemy('A'), new ResistanceFighterEnemy('A'),
                new ResistanceFighterEnemy('A'), new ResistanceFighterEnemy('A'),
                new ResistanceFighterEnemy('A'), new ResistanceFighterEnemy('A'),
                new ResistanceFighterEnemy('A'), new ResistanceFighterEnemy('A')));
    }

    private List<Enemy> makeQuadGoonGroup(int seed) {
        List<Enemy> result = new ArrayList<>(List.of(
                new QuadGoonBrawler('B'), new QuadGoonBrawler('B'),
                new QuadGoonHunter('A'), new QuadGoonHunter('A'),
                new QuadGoonImolator('C'), new QuadGoonImolator('C'),
                new QuadGoonMesmer('D'), new QuadGoonMesmer('D')));
        Collections.shuffle(result, new Random(seed));
        return result;
    }

    private List<Enemy> makeEliteQuadGroup() {
        List<Enemy> result = new ArrayList<>();
        result.addFirst(new QuadGoonJuggernaught('B'));
        result.addFirst(new QuadGoonJuggernaught('B'));
        result.addFirst(new QuadGoonJuggernaught('B'));
        result.add(new QuadGoonMedic('A'));
        result.add(new QuadGoonImolator('C'));
        result.add(new QuadGoonImolator('C'));
        result.add(new QuadGoonImolator('C'));
        result.add(new QuadGoonImolator('C'));
        result.add(new QuadGoonMedic('A'));
        result.add(new QuadGoonJuggernaught('B'));
        result.add(new QuadGoonJuggernaught('B'));
        result.add(new QuadGoonJuggernaught('B'));
        return result;
    }

    private GangWarsStrategicBuilding getStrategicPosition(Point gridPoint) {
        return MyLists.find(STRATEGIC_BUILDINGS,
                building -> building.getLocation().equals(gridPoint));
    }

    @Override
    protected void connectScenesToJunctions(List<QuestScene> scenes, List<QuestJunction> junctions) {

    }

    @Override
    public MyColors getBackgroundColor() {
        return MyColors.BLACK;
    }

    @Override
    public BackgroundMusic getMusic() {
        return BackgroundMusic.strongholdSong;
    }

    @Override
    public List<QuestBackground> getDecorations() {
        return decorations;
    }

    private boolean moveGroup(Model model, QuestState state, MovingEnemyGroup group) {
        ChooseNode node = group.getNode();
        QuestEdge edge = group.getEdgeToMoveTo(model, state, nodeGrid);
        if (edge != null && edge.getNode() instanceof ChooseNode) {
            GangWarStreetJunction destination = ((GangWarStreetJunction) edge.getNode());
            node.removeEnemyGroup(group);
            QuestSubView.animateAvatarAlongEdge(state, node.getPosition(), edge, group.getSprite());
            if ((group instanceof ResistanceMovementGroup && destination.hasEnemies()) ||
                (group instanceof QuadMovementGroup && destination.hasResistanceFighters())) {
                if (destination instanceof GangWarsStrategicJunction gws) {
                    state.println("The " + gws.name + " is under assault!");
                } else {
                    state.println("Fighting erupts on the streets between the Quad forces and the Resistance!");
                }
                boolean groupDefeated = false;
                do {
                    MovingEnemyGroup opponentGroup = destination.getGroup();
                    if (opponentGroup == null) {
                        break;
                    }
                    groupDefeated = !group.doAbstractedCombat(opponentGroup);
                    if (opponentGroup.isDefeated()) {
                        destination.removeEnemyGroup(opponentGroup);
                    }
                } while (!groupDefeated);

                if (groupDefeated) {
                    group.setDefeated(true);
                    if (group instanceof ResistanceMovementGroup) {
                        state.println("The Quad Forces are victorious!");
                    } else {
                        state.println("The Resistance Fighters are victorious!");
                    }
                    model.getLog().waitForAnimationToFinish();
                    return false;
                }

                if (group instanceof ResistanceMovementGroup) {
                    state.println("The Resistance Fighters are victorious!");
                    destination.defeatAllEnemies();
                    destination.clearEnemyGroups();
                } else {
                    state.println("The Quad Forces are victorious!");
                    MyLists.forEach(destination.resistanceFighters, rf -> rf.setDefeated(true));
                    destination.resistanceFighters.clear();
                }
                model.getLog().waitForAnimationToFinish();
            }
            destination.addEnemyGroup(group);
            group.setNode(destination);
            destination.possiblyClaim(state, group);
            if (questFailedOrSuccess()) {
                return true;
            }
        }
        return false;
    }

    private boolean questFailedOrSuccess() {
        return questIsSuccessful() || questIsFailed();
    }

    private boolean questIsFailed() {
        return MyLists.all(strategicBuildings, sb -> !sb.isResistanceControlled());
    }

    private boolean questIsSuccessful() {
        return MyLists.all(strategicBuildings, GangWarsStrategicJunction::isResistanceControlled);
    }

    public void moveQuadAndResistanceGroups(Model model, QuestState state) {
        state.setCursorEnabled(false);
        List<MovingEnemyGroup> groupsToMove = new ArrayList<>();
        groupsToMove.addAll(quadForces);
        groupsToMove.addAll(resistanceFighters);
        Collections.shuffle(groupsToMove);
        for (MovingEnemyGroup group : groupsToMove) {
            if (moveGroup(model, state, group)) {
                return; // Quest failed or succeeded
            }
        }
        quadForces.removeIf(MovingEnemyGroup::isDefeated);
        resistanceFighters.removeIf(MovingEnemyGroup::isDefeated);
        state.setCursorEnabled(true);
    }

    private void setControlNumbers() {
        int resistanceControlled = MyLists.intAccumulate(strategicBuildings, sb -> sb.isResistanceControlled() ? 1 : 0);
        int quadControlled = MyLists.intAccumulate(strategicBuildings, sb -> sb.isResistanceControlled() ? 0 : 1);

        decorations.get(0).sprite = CharSprite.make((resistanceControlled + "").charAt(0), MyColors.ORANGE);
        decorations.get(1).sprite = CharSprite.make((quadControlled + "").charAt(0), MyColors.PURPLE);
    }

    private class GangWarStreetJunction extends ChooseNode {

        private List<ResistanceMovementGroup> resistanceFighters = new ArrayList<>();
        public GangWarStreetJunction(int col, int row, List<QuestEdge> questEdges) {
            super(col, row, new AncientCityCombatTheme(), questEdges);
        }

        @Override
        public String getDescription(Model model) {
            if (!hasResistanceFighters()) {
                if (hasEnemies()) {
                    return "Combat Quad Forces (" + super.getNumberOfEnemies() + " left)";
                }
            }
            return "Lead Resistance Fighters (" + numberOfResistanceFighters() + " left)";
        }

        private int numberOfResistanceFighters() {
            return MyLists.intAccumulate(resistanceFighters, rfg -> rfg.getEnemies().size());
        }

        @Override
        public void removeEnemyGroup(MovingEnemyGroup group) {
            if (group instanceof ResistanceMovementGroup) {
                resistanceFighters.remove(group);
            } else {
                super.removeEnemyGroup(group);
            }
        }

        @Override
        public void addEnemyGroup(MovingEnemyGroup movingEnemyGroup) {
            if (movingEnemyGroup instanceof ResistanceMovementGroup) {
                resistanceFighters.add((ResistanceMovementGroup) movingEnemyGroup);
            } else {
                super.addEnemyGroup(movingEnemyGroup);
            }
        }

        @Override
        public void drawYourself(Model model, int xPos, int yPos) {
            super.drawYourself(model, xPos, yPos);
            if (hasResistanceFighters()) {
                resistanceFighters.getLast().drawYourself(model.getScreenHandler(), new Point(xPos, yPos));
            }
        }

        private boolean hasResistanceFighters() {
            return !resistanceFighters.isEmpty();
        }

        @Override
        public QuestEdge run(Model model, QuestState state) {
            QuestEdge edgeToReturn = super.run(model, state);
            if (questIsSuccessful()) {
                return new QuestEdge(getSuccessEndingNode());
            }
            if (questIsFailed()) {
                return new QuestEdge(getFailEndingNode());
            }
            return edgeToReturn;
        }

        @Override
        protected boolean preRunHook(Model model, QuestState state) {
            if (hasEnemies()) {
                if (runCombat(model, state, CombatAdvantage.Neither)) {
                    return true; // Fled
                }
            }

            if (hasResistanceFighters()) {
                for (ResistanceMovementGroup ru : resistanceFighters) {
                    state.print("There is a unit of Resistance Fighters here. Do you wish to direct them? (Y/N) ");
                    if (state.yesNoInput()) {
                        ru.directUnit(model, state, STRATEGIC_BUILDINGS);
                    }
                }
            }

            moveQuadAndResistanceGroups(model, state);
            increaseRound();
            spawnNewGroups(state);

            if (questFailedOrSuccess()) {
                return true; // Quest is over.
            }

            if (hasEnemies()) {
                if (runCombat(model, state, CombatAdvantage.Enemies)) {
                    return true; // Fled
                }
            }

            if (hasResistanceFighters()) {
                for (ResistanceMovementGroup ru : resistanceFighters) {
                    state.print("There is a unit of Resistance Fighters here. Do you wish to direct them? (Y/N) ");
                    if (state.yesNoInput()) {
                        ru.directUnit(model, state, STRATEGIC_BUILDINGS);
                    }
                }
            }
            return false;
        }

        private void increaseRound() {
            round += 1;
        }

        private void spawnNewGroups(QuestState state) {
            if (round % 18 == 15) {
                state.println("An elite Quad Unit has appeared on the streets.");
                addQuadGroup(new QuadMovementGroup("Quad Forces", makeEliteQuadGroup(),
                        List.of(new Point(4, 0), new Point(4, 1), new Point(5, 1),
                                new Point(5, 2), new Point(5, 3), new Point(4, 3),
                                new Point(3, 3), new Point(3, 4), new Point(3, 5),
                                new Point(3, 6), new Point(2, 6))));

            } else if (round % 6 == 3) {
                state.println("More Quad Forces have appeared on the streets.");
                addQuadGroup(new QuadMovementGroup("Quad Forces", makeQuadGoonGroup(1234),
                        List.of(new Point(3, 0), new Point(3, 1), new Point(3, 2),
                                new Point(3, 3), new Point(4, 3))));

            } else if (round % 6 == 0) {
                state.println("More Resistance Fighters have appeared on the streets.");
                addResistanceGroup(new ResistanceMovementGroup("Resistance Fighters",
                        makeResistanceFighterGroup(),
                        List.of(new Point(4, 7), new Point(4, 6), new Point(4, 5),
                                new Point(4, 4), new Point(4, 3))));
            }
        }

        public void possiblyClaim(QuestState state, MovingEnemyGroup group) { }

        public MovingEnemyGroup getGroup() {
            if (hasResistanceFighters()) {
                return resistanceFighters.getFirst();
            }
            if (hasEnemies()) {
                return super.getEnemies().getFirst();
            }
            return null;
        }
    }
    private class GangWarsStrategicJunction extends GangWarStreetJunction {
        private static final Sprite32x32 QUAD_CONTROL_SPRITE = new Sprite32x32("quadcontroljunc", "quest.png", 0x1C,
                MyColors.PURPLE, MyColors.PURPLE, MyColors.GRAY, MyColors.BROWN);
        private static final Sprite32x32 RESISTANCE_CONTROL_SPRITE = new Sprite32x32("quadcontroljunc", "quest.png", 0x1C,
                MyColors.ORANGE, MyColors.ORANGE, MyColors.GRAY, MyColors.BROWN);
        private final String name;
        private boolean resistanceControl;

        public GangWarsStrategicJunction(int col, int row, List<QuestEdge> questEdges, String name, boolean resistanceControl) {
            super(col, row, questEdges);
            this.name = name;
            this.resistanceControl = resistanceControl;
        }

        @Override
        protected boolean preRunHook(Model model, QuestState state) {
            if (super.preRunHook(model, state)) {
                return true;
            }
            if (!resistanceControl) {
                state.println("You've claimed the " + name + " Strategic Building for the Resistance!");
                resistanceControl = true;
                setControlNumbers();
                return questIsSuccessful();
            }
            return false;
        }

        @Override
        public void possiblyClaim(QuestState state, MovingEnemyGroup group) {
            if (group instanceof ResistanceMovementGroup) {
                if (!resistanceControl) {
                    state.println("The Resistance has taken control of the " + name + " Strategic Building!");
                    resistanceControl = true;
                    setControlNumbers();
                }
            } else { // Quad Forces
                if (resistanceControl) {
                    state.println("The Quad Forces has taken control of the " + name + " Strategic Building!");
                    resistanceControl = false;
                    setControlNumbers();
                }
            }
        }

        @Override
        public void drawYourself(Model model, int xPos, int yPos) {
            super.drawYourself(model, xPos, yPos);
            Sprite sprite;
            if (resistanceControl) {
                sprite = RESISTANCE_CONTROL_SPRITE;
            } else {
                sprite = QUAD_CONTROL_SPRITE;
            }
            model.getScreenHandler().register(sprite.getName(), new Point(xPos, yPos), sprite, 1);
        }

        public boolean isResistanceControlled() {
            return resistanceControl;
        }

        @Override
        public String getDescription(Model model) {
            return "Strategic Building - " + (resistanceControl ? "Resistance " : "Quad ") + " controlled. " +
                    super.getDescription(model);
        }
    }

    private List<QuestBackground> makeBackground() {
        List<QuestBackground> result = PastMainQuest.makeTopRowBackground();
        Sprite32x32 centralBuildingLeft = new Sprite32x32("centralBuildingLeft", "past_foreground.png", 0x14,
                MyColors.BLACK, MyColors.PEACH, MyColors.DARK_RED, MyColors.GRAY);
        result.set(3, new QuestBackground(new Point(3, 0), centralBuildingLeft));
        Sprite32x32 centralBuildingRight = new Sprite32x32("centralBuildingRight", "past_foreground.png", 0x15,
                MyColors.BLACK, MyColors.PEACH, MyColors.DARK_RED, MyColors.BLACK);
        result.set(4, new QuestBackground(new Point(4, 0), centralBuildingRight));

        Sprite32x32 street = new Sprite32x32("street", "world_foreground.png", 0x02, MyColors.GRAY,
                MyColors.BLACK, MyColors.GRAY_RED, MyColors.GRAY);
        Sprite32x32 bldgLowerWithStreet = new Sprite32x32("streetWithBldgLower", "world_foreground.png", 0x02, MyColors.GRAY,
                MyColors.BLACK, MyColors.GRAY_RED, List.of(new Sprite32x32("tratBldgLower", "past_foreground.png", 0x10,
                MyColors.BLACK, MyColors.PEACH, MyColors.DARK_RED, MyColors.BLACK)));
        Sprite32x32 bldgUpperWithStreet = new Sprite32x32("streetWithBldgUpper", "world_foreground.png", 0x02, MyColors.GRAY,
                MyColors.BLACK, MyColors.GRAY_RED, List.of(new Sprite32x32("tratBldgUpper", "past_foreground.png", 0x00,
                MyColors.BLACK, MyColors.PEACH, MyColors.DARK_RED, MyColors.BLACK)));
        for (int y = 0; y < 8; ++y) {
            for (int x = 0; x < 8; ++x) {
                Point p = new Point(x, y);
                Point below = new Point(x, y + 1);
                if (MyLists.any(STRATEGIC_BUILDINGS, bldg -> bldg.getLocation().equals(p))) {
                    result.add(new QuestBackground(p, bldgLowerWithStreet));
                } else if (MyLists.any(STRATEGIC_BUILDINGS, bldg -> bldg.getLocation().equals(below))) {
                    result.add(new QuestBackground(p, bldgUpperWithStreet));
                } else if (y > 0) {
                    result.add(new QuestBackground(new Point(x, y), street));
                }
            }
        }
        return result;
    }
}
