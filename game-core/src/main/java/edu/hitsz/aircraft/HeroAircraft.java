package edu.hitsz.aircraft;

import edu.hitsz.core.Playfield;
import edu.hitsz.core.SpriteType;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.shootStrategy.StraightShoot;

import java.util.List;

/**
 * 英雄飞机，游戏玩家操控
 * @author hitsz
 */
public class HeroAircraft extends AbstractAircraft {

    //每次射击发射子弹数量
    private int shootNum = 1;

    //子弹威力
    private int power = 30;

    //子弹射击方向 (向上发射：-1，向下发射：1)
    private int direction = -1;

    public HeroAircraft() {
        super(Playfield.WIDTH / 2, Playfield.HEIGHT - SpriteType.HERO.getHeight(), 0, 0, 100);
        shootStrategy = new StraightShoot();
    }

    @Override
    public void forward() {
        // 英雄机由鼠标控制，不通过forward函数移动
    }

    public void setShootNum(int shootNum) { this.shootNum = shootNum; }
    public int getShootNum() { return this.shootNum; }
    /**
     * 通过射击产生子弹
     * @return 射击出的子弹List
     */
    @Override
    public List<BaseBullet> shoot() {
        return this.shootStrategy.heroShootStrategy(this, this.direction, this.shootNum, this.power);
    }

    @Override
    public SpriteType getSpriteType() {
        return SpriteType.HERO;
    }
}
