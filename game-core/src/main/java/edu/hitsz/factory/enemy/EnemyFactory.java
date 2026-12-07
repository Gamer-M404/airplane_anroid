package edu.hitsz.factory.enemy;

import edu.hitsz.aircraft.AbstractAircraft;

import java.util.Random;

public interface EnemyFactory {
    AbstractAircraft create(Random random, int difficultyLevel);
}
