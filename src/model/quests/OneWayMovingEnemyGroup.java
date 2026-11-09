package model.quests;

import model.Model;
import model.enemies.Enemy;
import model.enemies.QuadGoonBrawler;
import model.states.QuestState;

import java.awt.*;
import java.util.List;

public abstract class OneWayMovingEnemyGroup extends MovingEnemyGroup {
    public OneWayMovingEnemyGroup(String name, List<Enemy> enemies, List<Point> path) {
        super(name, enemies, path);
    }

    @Override
    public QuestEdge getEdgeToMoveTo(Model model, QuestState state, QuestNode[][] nodeGrid) {
        if (getPathIndex() == getPath().size() - 1) {
            return null;
        }
        return super.getEdgeToMoveTo(model, state, nodeGrid);
    }
}
