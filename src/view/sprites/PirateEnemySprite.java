package view.sprites;

import model.races.Race;
import util.MyRandom;
import view.MyColors;

public class PirateEnemySprite extends LoopingSprite {

    public PirateEnemySprite(MyColors color) {
        super("pirate", "enemies.png", 0xE0, 32, 32);
        setColor1(MyColors.BLACK);
        setColor2(color);
        setColor3(MyRandom.sample(Race.getAllRaces()).getColor());
        setColor4(MyColors.LIGHT_GRAY);
        setFrames(4);
    }
}
