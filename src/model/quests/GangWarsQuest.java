package model.quests;

import model.Model;
import model.Party;
import model.characters.appearance.CharacterAppearance;
import model.characters.appearance.SilhouetteAppearance;
import model.combat.CombatAdvantage;
import model.enemies.QuadGoonBrawler;
import model.journal.PartSevenStoryPart;
import model.quests.scenes.ArrowlessEdge;
import model.states.QuestState;
import sound.BackgroundMusic;
import util.MyPair;
import view.MyColors;
import view.sprites.Sprite;
import view.sprites.Sprite32x32;
import view.subviews.QuestSubView;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

    private static final Map<Point, Boolean> STRATEGIC_POSITIONS = Map.of(
            new Point(1, 1), true,
            new Point(7, 2), false,
            new Point(2, 6), true,
            new Point(6, 7), false,
            new Point(4, 3), false);

    private List<GangWarsStrategicJunction> strategicBuildings;
    private List<MovingEnemyGroup> quadForces;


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
                if (STRATEGIC_POSITIONS.containsKey(gridPoint)) {
                    GangWarsStrategicJunction strategic = new GangWarsStrategicJunction(x, y, new ArrayList<>(),
                            STRATEGIC_POSITIONS.get(gridPoint));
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

        // So there's an exit
        nodeGrid[1][7].connectTo(new QuestEdge(getFailEndingNode()));

        return juncs;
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

    public void moveQuadAndResistanceGroups(Model model, QuestState state) {
        state.setCursorEnabled(false);
        for (MovingEnemyGroup group : quadForces) {
            ChooseNode node = group.getNode();
            QuestEdge edge = group.getEdgeToMoveTo(model, state, nodeGrid);
            if (edge != null && edge.getNode() instanceof ChooseNode) {
                ChooseNode destination = ((ChooseNode) edge.getNode());
                node.removeEnemyGroup(group);
                QuestSubView.animateAvatarAlongEdge(state, node.getPosition(), edge, group.getSprite());
                destination.addEnemyGroup(group);
                group.setNode(destination);
            }
        }
        state.setCursorEnabled(true);
    }

    private class GangWarStreetJunction extends ChooseNode {
        public GangWarStreetJunction(int col, int row, List<QuestEdge> questEdges) {
            super(col, row, questEdges);
        }

        @Override
        protected boolean preRunHook(Model model, QuestState state) {
            if (hasEnemies()) {
                if (runCombat(model, state, CombatAdvantage.Neither)) {
                    return true; // Fled
                }
            }
            moveQuadAndResistanceGroups(model, state);
            if (hasEnemies()) {
                if (runCombat(model, state, CombatAdvantage.Enemies)) {
                    return true; // Fled
                }
            }
            return false;
        }
    }

    private class GangWarsStrategicJunction extends GangWarStreetJunction {
        private static final Sprite32x32 QUAD_CONTROL_SPRITE = new Sprite32x32("quadcontroljunc", "quest.png", 0x13,
                MyColors.PURPLE, MyColors.PURPLE, MyColors.GRAY, MyColors.BROWN);
        private static final Sprite32x32 RESISTANCE_CONTROL_SPRITE = new Sprite32x32("quadcontroljunc", "quest.png", 0x13,
                MyColors.ORANGE, MyColors.ORANGE, MyColors.GRAY, MyColors.BROWN);
        private final boolean resistanceControl;

        public GangWarsStrategicJunction(int col, int row, List<QuestEdge> questEdges, boolean resistanceControl) {
            super(col, row, questEdges);
            this.resistanceControl = resistanceControl;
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
