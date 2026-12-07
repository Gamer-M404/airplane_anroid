package edu.hitsz.prop;

import edu.hitsz.core.SpriteType;
public class PropBlood extends AbstractProp{
    public PropBlood(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public SpriteType getSpriteType() {
        return SpriteType.BLOOD;
    }
}
