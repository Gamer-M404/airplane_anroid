package edu.hitsz.prop;

import edu.hitsz.core.SpriteType;
public class PropBomb extends AbstractProp{
    public PropBomb(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public SpriteType getSpriteType() {
        return SpriteType.BOMB;
    }
}
