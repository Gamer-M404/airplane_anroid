package edu.hitsz.factory.enemy;

import edu.hitsz.core.Playfield;
import edu.hitsz.core.SpriteType;
import java.util.Random;
import edu.hitsz.aircraft.enemies.EliteProEnemy;

public class EliteProEnemyFactory implements EnemyFactory{
    private final int baseSpeedX = 4;
    private final int baseSpeedY = 8;
    private final int baseHp = 60;
    @Override
    public EliteProEnemy create(Random random, int difficultyLevel) {
        int spx = baseSpeedX == 0 ? baseSpeedX : (baseSpeedX + difficultyLevel);
        int spy = baseSpeedY == 0 ? baseSpeedY : (baseSpeedY + difficultyLevel);
        int hp = baseHp + 5 * difficultyLevel;
        return new EliteProEnemy(
                (int) (random.nextDouble() * (Playfield.WIDTH - SpriteType.ELITE_PRO.getWidth())),
                (int) (random.nextDouble() * Playfield.HEIGHT * 0.05),
                spx,
                spy,
                hp
        );
    }

}
