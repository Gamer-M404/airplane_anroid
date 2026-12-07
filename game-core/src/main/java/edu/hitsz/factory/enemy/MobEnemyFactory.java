package edu.hitsz.factory.enemy;

import edu.hitsz.core.Playfield;
import edu.hitsz.core.SpriteType;
import java.util.Random;
import edu.hitsz.aircraft.enemies.MobEnemy;

public class MobEnemyFactory implements EnemyFactory {
    private final int baseSpeedX = 0;
    private final int baseSpeedY = 5;
    private final int baseHp = 30;
    @Override
    public MobEnemy create(Random random, int difficultyLevel) {
        int spx = baseSpeedX == 0 ? baseSpeedX : (baseSpeedX + difficultyLevel);
        int spy = baseSpeedY == 0 ? baseSpeedY : (baseSpeedY + difficultyLevel);
        int hp = baseHp + 5 * difficultyLevel;
        return new MobEnemy(
                (int) (random.nextDouble() * (Playfield.WIDTH - SpriteType.MOB.getWidth())),
                (int) (random.nextDouble() * Playfield.HEIGHT * 0.05),
                spx,
                spy,
                hp
        );
    }
}
