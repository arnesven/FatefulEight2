package view.sprites;

import view.MyColors;

public class DustCloudSprite extends LoopingSprite {

    public DustCloudSprite() {
        super("dustcloud", "battle_symbols.png", 0x10, 32, 32);
        setFrames(4);
        setDelay(8);
        setColor1(MyColors.GRAY);
        setColor2(MyColors.LIGHT_GRAY);
        setColor3(MyColors.BEIGE);
        setColor4(MyColors.WHITE);
    }
}
