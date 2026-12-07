package edu.hitsz.factory.enemy;

import edu.hitsz.core.Playfield;
import edu.hitsz.core.SpriteType;
import java.util.Random;
import edu.hitsz.aircraft.enemies.ElitePlusEnemy;

public class ElitePlusEnemyFactory implements EnemyFactory{
    private final int baseSpeedX = 2;
    private final int baseSpeedY = 6;
    private final int baseHp = 50;
    @Override
    public ElitePlusEnemy create(Random random, int difficultyLevel) {
        int spx = baseSpeedX == 0 ? baseSpeedX : (baseSpeedX + difficultyLevel);
        int spy = baseSpeedY == 0 ? baseSpeedY : (baseSpeedY + difficultyLevel);
        int hp = baseHp + 5 * difficultyLevel;
        return new ElitePlusEnemy(
                (int) (random.nextDouble() * (Playfield.WIDTH - SpriteType.ELITE_PLUS.getWidth())),
                (int) (random.nextDouble() * Playfield.HEIGHT * 0.05),
                spx,
                spy,
                hp
        );
    }
}
