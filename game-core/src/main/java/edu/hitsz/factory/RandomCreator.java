package edu.hitsz.factory;

import edu.hitsz.factory.enemy.EliteEnemyFactory;
import edu.hitsz.factory.enemy.ElitePlusEnemyFactory;
import edu.hitsz.factory.enemy.EliteProEnemyFactory;
import edu.hitsz.factory.enemy.EnemyFactory;
import edu.hitsz.factory.enemy.MobEnemyFactory;
import edu.hitsz.factory.prop.PropFactory;
import edu.hitsz.prop.AbstractProp;

import java.util.Random;

public class RandomCreator {
    private final PropFactory propFactory = new PropFactory();
    private final Random random;

    public RandomCreator(Random random) {
        this.random = random;
    }

    public EnemyFactory randomlyCreateEnemy() {
        double roll = random.nextDouble();
        if (roll < 0.40) {
            return new MobEnemyFactory();
        }
        if (roll < 0.70) {
            return new EliteEnemyFactory();
        }
        if (roll < 0.95) {
            return new ElitePlusEnemyFactory();
        }
        return new EliteProEnemyFactory();
    }

    public AbstractProp randomlyCreateProp(int x, int y, int speedX, int speedY) {
        double roll = random.nextDouble();
        if (roll < 0.20) {
            return propFactory.create(x, y, speedX, speedY, "PropBlood");
        }
        if (roll < 0.40) {
            return propFactory.create(x, y, speedX, speedY, "PropBomb");
        }
        if (roll < 0.60) {
            return propFactory.create(x, y, speedX, speedY, "PropBullet");
        }
        if (roll < 0.80) {
            return propFactory.create(x, y, speedX, speedY, "PropBulletPlus");
        }
        return propFactory.create(x, y, speedX, speedY, "PropFreeze");
    }

    public boolean shouldDropProp() {
        return random.nextDouble() < 0.30;
    }

    public int[] randomSpeed() {
        return new int[]{1 + random.nextInt(14), 1 + random.nextInt(14)};
    }
}
