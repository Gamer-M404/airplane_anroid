package edu.hitsz.factory.enemy;

import edu.hitsz.core.Playfield;
import edu.hitsz.core.SpriteType;
import java.util.Random;
import edu.hitsz.aircraft.enemies.BossEnemy;

public class BossEnemyFactory implements EnemyFactory{
    private final int baseSpeedX = 1;
    private final int baseSpeedY = 0;
    private final int baseHp = 300;
    @Override
    public BossEnemy create(Random random, int difficultyLevel) {
        int spx = baseSpeedX == 0 ? baseSpeedX : (baseSpeedX + difficultyLevel);
        int spy = baseSpeedY == 0 ? baseSpeedY : (baseSpeedY + difficultyLevel);
        int hp = baseHp + 10 * difficultyLevel;
        return new BossEnemy(
                (int) (random.nextDouble() * (Playfield.WIDTH - SpriteType.BOSS.getWidth())),
                (int) (random.nextDouble() * Playfield.HEIGHT * 0.05),
                spx,
                spy,
                hp
        );
    }
}
