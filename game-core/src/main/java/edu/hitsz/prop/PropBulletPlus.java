package edu.hitsz.prop;

import edu.hitsz.core.SpriteType;
public class PropBulletPlus extends AbstractProp{
    public PropBulletPlus(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public SpriteType getSpriteType() {
        return SpriteType.BULLET_PLUS;
    }
}
