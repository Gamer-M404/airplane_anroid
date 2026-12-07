package edu.hitsz.prop;

import edu.hitsz.core.SpriteType;
public class PropBullet extends AbstractProp{
    public PropBullet(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public SpriteType getSpriteType() {
        return SpriteType.BULLET;
    }
}
