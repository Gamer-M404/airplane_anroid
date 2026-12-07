package edu.hitsz.core;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.aircraft.enemies.BossEnemy;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.factory.RandomCreator;
import edu.hitsz.factory.enemy.BossEnemyFactory;
import edu.hitsz.observer.BombTrigger;
import edu.hitsz.observer.FreezeTrigger;
import edu.hitsz.observer.PropObserver;
import edu.hitsz.prop.AbstractProp;
import edu.hitsz.shootStrategy.NoneShoot;
import edu.hitsz.shootStrategy.RingShoot;
import edu.hitsz.shootStrategy.ScatterShoot;
import edu.hitsz.shootStrategy.StraightShoot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Owns a single match. Call input, step and snapshot methods on the same thread. */
public final class GameEngine {
    private static final int ENEMY_LIMIT = 5;
    private static final int BASE_CYCLE = 10;
    private static final int DIFFICULTY_INTERVAL = Playfield.ticksForSeconds(20);

    private final Difficulty difficulty;
    private final Random random;
    private final RandomCreator randomCreator;
    private final HeroAircraft hero = new HeroAircraft();
    private final List<AbstractAircraft> enemies = new ArrayList<>();
    private final List<BaseBullet> heroBullets = new ArrayList<>();
    private final List<BaseBullet> enemyBullets = new ArrayList<>();
    private final List<AbstractProp> props = new ArrayList<>();
    private final BombTrigger bomb = new BombTrigger();
    private final FreezeTrigger freeze = new FreezeTrigger();

    private int tick;
    private int difficultyLevel;
    private int enemySpawnCounter;
    private int shootCounter;
    private int score;
    private int scoreSinceBoss;
    private int firepowerEndTick;
    private boolean superFirepower;
    private boolean bossActive;
    private boolean gameOver;

    public GameEngine(Difficulty difficulty) {
        this(difficulty, new Random());
    }

    public GameEngine(Difficulty difficulty, long seed) {
        this(difficulty, new Random(seed));
    }

    GameEngine(Difficulty difficulty, Random random) {
        this.difficulty = Objects.requireNonNull(difficulty);
        this.random = random;
        this.randomCreator = new RandomCreator(random);
    }

    /** Moves the hero in logical coordinates, keeping the full sprite inside the field. */
    public void moveHero(float x, float y) {
        if (gameOver || !Float.isFinite(x) || !Float.isFinite(y)) {
            return;
        }
        int halfWidth = hero.getWidth() / 2;
        int halfHeight = hero.getHeight() / 2;
        hero.setLocation(
                Math.max(halfWidth, Math.min(Playfield.WIDTH - (hero.getWidth() - halfWidth), x)),
                Math.max(halfHeight, Math.min(Playfield.HEIGHT - (hero.getHeight() - halfHeight), y)));
    }

    /** Advances exactly 40 ms of simulation and returns the events from this tick. */
    public List<GameEvent> step() {
        if (gameOver) {
            return Collections.emptyList();
        }
        List<GameEvent> events = new ArrayList<>();
        tick++;
        if (difficulty != Difficulty.EASY && tick % DIFFICULTY_INTERVAL == 0) {
            difficultyLevel++;
        }
        updateStatus();
        spawnEnemies(events);
        shoot();
        heroBullets.forEach(BaseBullet::forward);
        enemyBullets.forEach(BaseBullet::forward);
        props.forEach(AbstractProp::forward);
        enemies.forEach(AbstractAircraft::forward);
        checkCollisions(events);
        cleanUp();
        if (hero.getHp() == 0) {
            gameOver = true;
            events.add(GameEvent.GAME_OVER);
        }
        return Collections.unmodifiableList(events);
    }

    public GameSnapshot snapshot() {
        List<GameSnapshot.Sprite> sprites = new ArrayList<>();
        appendSprites(sprites, enemyBullets);
        appendSprites(sprites, heroBullets);
        appendSprites(sprites, enemies);
        appendSprites(sprites, props);
        sprites.add(spriteOf(hero));
        return new GameSnapshot(score, hero.getHp(), hero.getMaxHp(), gameOver, sprites);
    }

    private static void appendSprites(List<GameSnapshot.Sprite> sprites,
                                      List<? extends AbstractFlyingObject> objects) {
        for (AbstractFlyingObject object : objects) {
            sprites.add(spriteOf(object));
        }
    }

    private static GameSnapshot.Sprite spriteOf(AbstractFlyingObject object) {
        return new GameSnapshot.Sprite(object.getSpriteType(), object.getLocationX(), object.getLocationY());
    }

    private void updateStatus() {
        enemies.forEach(AbstractAircraft::advanceStatus);
        enemyBullets.forEach(BaseBullet::advanceStatus);
        if (firepowerEndTick != 0 && tick >= firepowerEndTick) {
            firepowerEndTick = 0;
            superFirepower = false;
            hero.setShootNum(1);
            hero.setShootStrategy(new StraightShoot());
        }
    }

    private void spawnEnemies(List<GameEvent> events) {
        if (++enemySpawnCounter < Math.max(1, BASE_CYCLE - difficultyLevel)) {
            return;
        }
        enemySpawnCounter = 0;
        if (enemies.size() < ENEMY_LIMIT) {
            AbstractAircraft enemy = randomCreator.randomlyCreateEnemy().create(random, difficultyLevel);
            switch (enemy.getSpriteType()) {
                case MOB -> enemy.setShootStrategy(new NoneShoot());
                case ELITE_PRO -> enemy.setShootStrategy(new ScatterShoot());
                default -> enemy.setShootStrategy(new StraightShoot());
            }
            registerResponder((PropObserver) enemy);
            enemies.add(enemy);
        }
        if (difficulty != Difficulty.EASY && !bossActive && scoreSinceBoss >= 100) {
            BossEnemy boss = new BossEnemyFactory().create(random, difficultyLevel);
            boss.setShootStrategy(new RingShoot());
            enemies.add(boss);
            bossActive = true;
            events.add(GameEvent.BOSS_ENTERED);
        }
    }

    private void shoot() {
        int shootCycle = difficulty == Difficulty.HARD
                ? Math.max(1, BASE_CYCLE - difficultyLevel) : BASE_CYCLE;
        if (++shootCounter < shootCycle) {
            return;
        }
        shootCounter = 0;
        heroBullets.addAll(hero.shoot());
        for (AbstractAircraft enemy : enemies) {
            List<BaseBullet> shots = enemy.shoot();
            for (BaseBullet bullet : shots) {
                registerResponder((PropObserver) bullet);
            }
            enemyBullets.addAll(shots);
        }
    }

    private void registerResponder(PropObserver responder) {
        bomb.addResponders(responder);
        freeze.addResponders(responder);
    }

    private void checkCollisions(List<GameEvent> events) {
        for (BaseBullet bullet : enemyBullets) {
            if (!bullet.notValid() && hero.crash(bullet)) {
                hero.decreaseHp(bullet.getPower());
                bullet.vanish();
                events.add(GameEvent.BULLET_HIT);
            }
        }

        for (BaseBullet bullet : heroBullets) {
            if (bullet.notValid()) {
                continue;
            }
            for (AbstractAircraft enemy : enemies) {
                if (!enemy.notValid() && enemy.crash(bullet)) {
                    enemy.decreaseHp(bullet.getPower());
                    bullet.vanish();
                    events.add(GameEvent.BULLET_HIT);
                    if (enemy.notValid()) {
                        enemyDestroyed(enemy, events);
                    }
                    break;
                }
            }
        }

        for (AbstractAircraft enemy : enemies) {
            if (!enemy.notValid() && hero.crash(enemy)) {
                enemy.vanish();
                hero.decreaseHp(hero.getHp());
                break;
            }
        }

        if (hero.getHp() > 0) {
            for (AbstractProp prop : props) {
                if (!prop.notValid() && hero.crash(prop)) {
                    collectProp(prop);
                    prop.vanish();
                    events.add(GameEvent.SUPPLY_COLLECTED);
                }
            }
        }
    }

    private void enemyDestroyed(AbstractAircraft enemy, List<GameEvent> events) {
        events.add(GameEvent.ENEMY_DESTROYED);
        int[] speed = randomCreator.randomSpeed();
        if (enemy.getSpriteType() == SpriteType.BOSS) {
            bossActive = false;
            scoreSinceBoss = 0;
            score += 500;
            events.add(GameEvent.BOSS_DEFEATED);
            for (int i = 0; i < 3; i++) {
                dropProp(enemy, speed);
            }
        } else {
            score += 10;
            scoreSinceBoss += 10;
            if (randomCreator.shouldDropProp()) {
                dropProp(enemy, speed);
            }
        }
    }

    private void dropProp(AbstractAircraft enemy, int[] speed) {
        props.add(randomCreator.randomlyCreateProp(
                enemy.getLocationX(), enemy.getLocationY(), speed[0], speed[1]));
    }

    private void collectProp(AbstractProp prop) {
        switch (prop.getSpriteType()) {
            case BLOOD -> hero.setHp(Math.min(hero.getHp() + 20, hero.getMaxHp()));
            case BOMB -> bomb.trigger();
            case FREEZE -> freeze.trigger();
            case BULLET -> {
                if (firepowerEndTick == 0) {
                    hero.setShootNum(3);
                    hero.setShootStrategy(new ScatterShoot());
                    firepowerEndTick = tick + Playfield.ticksForSeconds(10);
                }
            }
            case BULLET_PLUS -> {
                if (!superFirepower) {
                    superFirepower = true;
                    hero.setShootNum(10);
                    hero.setShootStrategy(new RingShoot());
                    firepowerEndTick = tick + Playfield.ticksForSeconds(7);
                }
            }
            default -> throw new IllegalStateException("Unexpected prop: " + prop.getSpriteType());
        }
    }

    private void cleanUp() {
        enemyBullets.removeIf(AbstractFlyingObject::notValid);
        heroBullets.removeIf(AbstractFlyingObject::notValid);
        enemies.removeIf(AbstractFlyingObject::notValid);
        props.removeIf(AbstractFlyingObject::notValid);
        bomb.removeInactiveResponders();
        freeze.removeInactiveResponders();
    }
}
