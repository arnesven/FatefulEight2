package model.quests;

import model.Model;
import model.classes.Skill;
import model.enemies.Enemy;
import model.states.QuestState;
import util.MyLists;
import util.MyRandom;
import view.subviews.ArrowMenuSubView;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ResistanceMovementGroup extends OneWayMovingEnemyGroup {

    private static final int DIFFICULTY_TO_LEAD = 10;

    public ResistanceMovementGroup(String name, List<Enemy> enemies, List<Point> points) {
        super(name, enemies, points);
    }

    public void directUnit(Model model, QuestState state, List<GangWarsStrategicBuilding> strategicBuildings) {
        boolean success = model.getParty().doSoloSkillCheck(model, state, Skill.Leadership, DIFFICULTY_TO_LEAD);
        if (success) {
            state.println("Where would you like to send the Resistance Fighters?");
            List<GangWarsStrategicBuilding> bldgs = new ArrayList<>(strategicBuildings);
            bldgs.removeIf(bldg -> bldg.getLocation().equals(this.getNode().getPosition()));
            List<String> optionList = MyLists.transform(bldgs,
                    GangWarsStrategicBuilding::getName);
            int[] selectedAction = new int[1];
            model.setSubView(new ArrowMenuSubView(model.getSubView(),
                    optionList, 10, 20, ArrowMenuSubView.SOUTH_WEST) {
                @Override
                protected void enterPressed(Model model, int cursorPos) {
                    selectedAction[0] = cursorPos;
                    model.setSubView(getPrevious());
                }
            });
            state.waitForReturnSilently(true);
            this.resetPath(ResistanceMovementGroup.makePathToStrategicBuilding(this.getNode().getPosition(),
                    bldgs.get(selectedAction[0]).getLocation()));
        } else {
            state.println("The Resistance Fighters decline to follow your orders.");
        }
    }

    public static List<Point> makePathToStrategicBuilding(Point from, Point to) {
        List<Point> path = new ArrayList<>();
        Point current = new Point(from);
        path.add(new Point(current));
        do {
            boolean moveHorizontally = current.x != to.x;
            boolean moveVertically = current.y != to.y;
            if (moveVertically && moveHorizontally) {
                if (MyRandom.flipCoin()) {
                    moveHorizontally = false;
                } else {
                    moveVertically = false;
                }
            }

            if (moveVertically) {
                if (current.y > to.y) {
                    current.y--;
                } else {
                    current.y++;
                }
            }

            if (moveHorizontally) {
                if (current.x > to.x) {
                    current.x--;
                } else {
                    current.x++;
                }
            }

            path.add(new Point(current));
        } while (!current.equals(to));
        return path;
    }
}
