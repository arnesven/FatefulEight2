package model.quests;

import model.enemies.Enemy;
import model.enemies.QuadGoonBrawler;

import java.awt.*;
import java.util.List;

public class QuadMovementGroup extends OneWayMovingEnemyGroup {
    public QuadMovementGroup(String name, List<Enemy> enemies, List<Point> path) {
        super(name, enemies, path);
    }
}
