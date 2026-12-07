package edu.hitsz.prop;

import edu.hitsz.core.SpriteType;
public class PropFreeze extends AbstractProp{
    public PropFreeze(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public SpriteType getSpriteType() {
        return SpriteType.FREEZE;
    }
}
