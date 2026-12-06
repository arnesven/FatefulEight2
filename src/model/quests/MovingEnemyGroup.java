package model.quests;

import model.Model;
import model.enemies.Enemy;
import model.states.QuestState;
import util.MyRandom;
import view.ScreenHandler;
import view.sprites.Sprite;

import java.awt.*;
import java.util.List;

public class MovingEnemyGroup {
    private final List<Enemy> enemies;
    private List<Point> path;
    private final String name;
    private int pathIndex;
    private ChooseNode node;
    private boolean defeated = false;

    public MovingEnemyGroup(String name, List<Enemy> enemies, List<Point> path, int pathIndex) {
        this.name = name;
        this.enemies = enemies;
        this.path = path;
        this.pathIndex = pathIndex;
    }

    public MovingEnemyGroup(String name, List<Enemy> enemies, List<Point> path) {
        this(name, enemies, path, 0);
    }

    public Sprite getSprite() {
        return enemies.get(0).getAvatar();
    }

    public void drawYourself(ScreenHandler screenHandler, Point point) {
        Sprite sprite = getSprite();
        screenHandler.register(sprite.getName(), point, sprite, 2);
    }

    public void setNode(ChooseNode chooseNode) {
        this.node = chooseNode;
    }

    public ChooseNode getNode() {
        return node;
    }

    public QuestEdge getEdgeToMoveTo(Model model, QuestState state, QuestNode[][] nodeGrid) {
        if (defeated) {
            return null;
        }
        pathIndex = (pathIndex + 1) % path.size();
        QuestNode destination = nodeGrid[path.get(pathIndex).x][path.get(pathIndex).y];
        for (QuestEdge edge : getNode().getConnections()) {
            if (edge.getNode() == destination) {
                return edge;
            }
        }
        return null;
    }

    protected int getPathIndex() {
        return pathIndex;
    }

    protected List<Point> getPath() {
        return path;
    }

    public void setOnPath(QuestNode[][] nodeGrid) {
        int x = path.get(pathIndex).x;
        int y = path.get(pathIndex).y;
        ((ChooseNode)nodeGrid[x][y]).addEnemyGroup(this);
        setNode((ChooseNode)nodeGrid[x][y]);
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public void setDefeated(boolean allDead) {
        this.defeated = allDead;
    }

    public boolean isDefeated() {
        return defeated;
    }

    public String getName() {
        return name;
    }

    public void resetPath(List<Point> points) {
        path = points;
        pathIndex = 0;
    }

    /**
     * Runs a "mini combat" between the groups.
     * In each round, kill one enemy belonging to either group.
     * The killing is proportional to the size of each group.
     * E.g. if 9 enemies faces 1, they will have a 90% chance of killing
     * the single opponent in the first round.
     * @param other, the other group.
     * @return true if this group is victorious, false otherwise
     */
    public boolean doAbstractedCombat(MovingEnemyGroup other) {
        while (!enemies.isEmpty() && !other.enemies.isEmpty()) {
            int killRoll = MyRandom.randInt(enemies.size() + other.enemies.size());
            if (killRoll < enemies.size()) {
                System.out.println("One of " + other.name + " killed.");
                other.enemies.remove(MyRandom.randInt(other.enemies.size()));
            } else {
                System.out.println("One of " + name + " killed.");
                enemies.remove(MyRandom.randInt(enemies.size()));
            }
        }
        if (enemies.size() > other.enemies.size()) {
            other.setDefeated(true);
            return true;
        }
        setDefeated(true);
        return false;
    }
}
