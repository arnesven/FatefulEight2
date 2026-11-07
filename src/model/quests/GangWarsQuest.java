package model.quests;

import model.Model;
import model.characters.appearance.CharacterAppearance;
import model.characters.appearance.SilhouetteAppearance;
import model.classes.Skill;
import model.combat.CombatAdvantage;
import model.enemies.PirateEnemy;
import model.enemies.QuadGoonBrawler;
import model.journal.PartSevenStoryPart;
import model.quests.scenes.ArrowlessEdge;
import model.states.QuestState;
import sound.BackgroundMusic;
import util.MyLists;
import util.MyPair;
import util.MyRandom;
import view.MyColors;
import view.sprites.Sprite;
import view.sprites.Sprite32x32;
import view.subviews.ArrowMenuSubView;
import view.subviews.QuestSubView;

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


    public GangWarsQuest() {
        super(QUEST_NAME, "", QuestDifficulty.VERY_HARD, new Reward(500), 0,
                INTRO_TEXT, ENDING_TEXT);
    }

    @Override
    public MyPair<CharacterAppearance, String> getQuestGiver(Model model, PartSevenStoryPart partSevenStoryPart) {
        return new MyPair<>(new SilhouetteAppearance(), "Resistance Fighter");
    }

    @Override
    public MainQuest copy() {
        return new GangWarsQuest();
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

        quadForces = new ArrayList<>();
        quadForces.add(new OneWayMovingEnemyGroup("Quad Forces", List.of(new QuadGoonBrawler('A')),
                List.of(new Point(3, 2), new Point(2, 2), new Point(2, 1), new Point(1, 1))));
        quadForces.getFirst().setOnPath(nodeGrid);

        resistanceFighters = new ArrayList<>();
        resistanceFighters.add(new ResistanceMovementGroup("Resistance Fighters",
                List.of(new PirateEnemy('A')),
                List.of(new Point(1, 6), new Point(2, 6), new Point(3, 6),
                        new Point(4, 6), new Point(5, 6), new Point(7, 6))));
        resistanceFighters.getFirst().setOnPath(nodeGrid);

        // So there's an exit
        nodeGrid[1][7].connectTo(new QuestEdge(getFailEndingNode()));

        return juncs;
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

    private void moveGroup(Model model, QuestState state, MovingEnemyGroup group) {
        ChooseNode node = group.getNode();
        QuestEdge edge = group.getEdgeToMoveTo(model, state, nodeGrid);
        if (edge != null && edge.getNode() instanceof ChooseNode) {
            GangWarStreetJunction destination = ((GangWarStreetJunction) edge.getNode());
            node.removeEnemyGroup(group);
            QuestSubView.animateAvatarAlongEdge(state, node.getPosition(), edge, group.getSprite());
            destination.addEnemyGroup(group);
            group.setNode(destination);
            // TODO: If quad forces and resistance fighters in same space, they fight...
            destination.possiblyClaim(state, group);
        }
    }

    public void moveQuadAndResistanceGroups(Model model, QuestState state) {
        state.setCursorEnabled(false);
        List<MovingEnemyGroup> groupsToMove = new ArrayList<>();
        groupsToMove.addAll(quadForces);
        groupsToMove.addAll(resistanceFighters);
        Collections.shuffle(groupsToMove);
        for (MovingEnemyGroup group : groupsToMove) {
            moveGroup(model, state, group);
        }
        state.setCursorEnabled(true);
    }

    private class GangWarStreetJunction extends ChooseNode {

        private List<ResistanceMovementGroup> resistanceFighters = new ArrayList<>();

        public GangWarStreetJunction(int col, int row, List<QuestEdge> questEdges) {
            super(col, row, questEdges);
        }

        @Override
        public String getDescription(Model model) {
            if (!hasResistanceFighters()) {
                return super.getDescription(model);
            }
            return "Lead Resistance Fighters";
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
            // TODO: Check if quest is failed or successful
            return false;
        }

        public void possiblyClaim(QuestState state, MovingEnemyGroup group) { }
    }

    private class GangWarsStrategicJunction extends GangWarStreetJunction {
        private static final Sprite32x32 QUAD_CONTROL_SPRITE = new Sprite32x32("quadcontroljunc", "quest.png", 0x13,
                MyColors.PURPLE, MyColors.PURPLE, MyColors.GRAY, MyColors.BROWN);
        private static final Sprite32x32 RESISTANCE_CONTROL_SPRITE = new Sprite32x32("quadcontroljunc", "quest.png", 0x13,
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
            }
            return false;
        }

        @Override
        public void possiblyClaim(QuestState state, MovingEnemyGroup group) {
            if (group instanceof ResistanceMovementGroup) {
                if (!resistanceControl) {
                    state.println("The Resistance has taken control of the " + name + " Strategic Building!");
                    resistanceControl = true;
                }
            } else { // Quad Forces
                if (resistanceControl) {
                    state.println("The Quad Forces has taken control of the " + name + " Strategic Building!");
                    resistanceControl = false;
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

        @Override
        public String getDescription(Model model) {
            return "Strategic Building - " + (resistanceControl ? "Resistance " : "Quad ") + " controlled. " +
                    super.getDescription(model);
        }
    }
}
