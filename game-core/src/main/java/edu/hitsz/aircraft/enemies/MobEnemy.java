package edu.hitsz.aircraft.enemies;

import edu.hitsz.core.Playfield;
import edu.hitsz.core.SpriteType;
import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.observer.PropObserver;

import java.util.List;

/**
 * 普通敌机
 * 不可射击、不掉落道具
 * @author hitsz
 */
public class MobEnemy extends AbstractAircraft implements PropObserver {
    public MobEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
    }

    @Override
    public void forward() {
        super.forward();
        // 判定 y 轴向下飞行出界
        if (locationY >= Playfield.HEIGHT ) {
            vanish();
        }
    }

    @Override
    public List<BaseBullet> shoot() {
        return this.shootStrategy.enemyShootStrategy(this, 0,0, 0);
    }

    @Override
    public void onBombPicked() {
        // 坠毁
        this.vanish();
    }

    @Override
    public void onFreezePicked() {
        // 永久静止
        this.freeze(-1, true, true);
    }

    @Override
    public SpriteType getSpriteType() {
        return SpriteType.MOB;
    }
}
