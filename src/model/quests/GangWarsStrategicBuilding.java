package model.quests;

import java.awt.*;

public class GangWarsStrategicBuilding {

    private final String name;
    private final Point location;
    private final boolean resistanceControlled;

    public GangWarsStrategicBuilding(String name, Point location, boolean resistanceControlled) {
        this.name = name;
        this.location = location;
        this.resistanceControlled = resistanceControlled;
    }

    public Point getLocation() {
        return location;
    }

    public boolean isResistanceControlled() {
        return resistanceControlled;
    }

    public String getName() {
        return name;
    }
}
