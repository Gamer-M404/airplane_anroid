package edu.hitsz.aircraft.enemies;

import edu.hitsz.core.SpriteType;


public class ElitePlusEnemy extends EliteEnemy {
    public ElitePlusEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        this.setPower(30);
        this.setShootNum(2);
    }

    @Override
    public void onBombPicked() {
        // 坠毁
        super.onBombPicked();
    }

    @Override
    public void onFreezePicked() {
        // 静止3s后恢复
        freeze(3, true, false);
    }

    @Override
    public SpriteType getSpriteType() {
        return SpriteType.ELITE_PLUS;
    }
}
