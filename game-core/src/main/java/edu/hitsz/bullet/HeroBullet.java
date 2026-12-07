package edu.hitsz.bullet;

import edu.hitsz.core.SpriteType;
/**
 * 英雄机子弹
 * @Author hitsz
 */
public class HeroBullet extends BaseBullet {

    public HeroBullet(int locationX, int locationY, int speedX, int speedY, int power) {
        super(locationX, locationY, speedX, speedY, power);
    }

    @Override
    public SpriteType getSpriteType() {
        return SpriteType.HERO_BULLET;
    }
}
