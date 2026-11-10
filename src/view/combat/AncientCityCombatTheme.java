package view.combat;

import model.Model;
import view.MyColors;
import view.sprites.Sprite;
import view.sprites.Sprite32x16;
import view.sprites.Sprite32x32;
import view.sprites.Sprite32x64;

import java.util.Random;

import static view.combat.TownCombatTheme.*;

public class AncientCityCombatTheme extends CombatTheme {

    private static final Sprite TOP_ROW_DAY = new Sprite32x64("tallbldgbg", "past_foreground.png", 0x03,
            MyColors.BLACK, MyColors.BEIGE, MyColors.DARK_GRAY, MyColors.GRAY);
    private static final Sprite TOP_ROW_TIP_DAY = new Sprite32x32("tallbldgbg", "past_foreground.png", 0x04,
            MyColors.BLACK, MyColors.BEIGE, MyColors.DARK_GRAY, MyColors.CYAN);
    private static final Sprite32x16 PATH = new Sprite32x16("ancientcitycombatthemepath", "world_foreground.png",
            0x02, MyColors.GRAY, MyColors.BLACK, MyColors.GRAY_RED, MyColors.DARK_GRAY);


    @Override
    public void drawBackground(Model model, int xOffset, int yOffset) {
        for (int x = 0; x < 8; ++x) {
            model.getScreenHandler().put(xOffset + x * 4, yOffset, TOP_ROW_TIP_DAY);
            model.getScreenHandler().put(xOffset + x * 4, yOffset + 2, TOP_ROW_DAY);
            model.getScreenHandler().put(xOffset + x * 4, yOffset + 10, PATH);
        }
        Random random = new Random(321);
        for (int i = 3; i < 9; ++i) {
            for (int j = 0; j < 8; ++j) {
                int rnd = random.nextInt(16);
                if (i+j == rnd) {
                    model.getScreenHandler().put(xOffset + j * 4, yOffset + i * 4, ground2);
                } else if (i+j+1 == rnd) {
                    model.getScreenHandler().put(xOffset + j * 4, yOffset + i * 4, ground3);
                } else if (i+j+2 == rnd) {
                    model.getScreenHandler().put(xOffset + j * 4, yOffset + i * 4, ground4);
                } else {
                    model.getScreenHandler().put(xOffset + j * 4, yOffset + i * 4, ground);
                }
            }
        }
    }
}
