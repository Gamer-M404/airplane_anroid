package edu.hitsz.aircraft.enemies;

import edu.hitsz.core.SpriteType;
import edu.hitsz.bullet.BaseBullet;

import java.util.List;

public class EliteEnemy extends MobEnemy{
    // 子弹的伤害
    protected int power = 20;

    // 子弹的方向
    protected int direction = 1;

    // 发射子弹的数目
    protected int shootNum = 1;

    public EliteEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
    }

    public int getPower(){
        return this.power;
    }
    public void setPower(int power){
        this.power = power;
    }

    public int getShootNum() { return shootNum; }

    public void setShootNum(int shootNum) { this.shootNum = shootNum; }

    @Override
    public List<BaseBullet> shoot() {
        if(this.getFreezed()){
            // 冻结不发射子弹
            return this.shootStrategy.enemyShootStrategy(this, 0,0, 0);
        }else{
            return this.shootStrategy.enemyShootStrategy(this, this.direction, this.shootNum, this.power);
        }
    }

    @Override
    public void onBombPicked() {
        // 坠毁
        super.onBombPicked();
    }

    @Override
    public void onFreezePicked() {
        // 静止4s后恢复
        this.freeze(4, true, false);
    }

    @Override
    public SpriteType getSpriteType() {
        return SpriteType.ELITE;
    }
}
