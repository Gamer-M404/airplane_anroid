package edu.hitsz.core;

import edu.hitsz.aircraft.enemies.EliteProEnemy;
import edu.hitsz.aircraft.enemies.MobEnemy;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.observer.BombTrigger;

import java.util.List;
import java.util.Random;

/** Dependency-free regression checks for the ported rules. */
public final class GameCoreChecks {
    public static void main(String[] args) {
        checkFirstSpawnAndShot();
        checkIndependentMatches();
        checkGameOver();
        checkFreezeClockAndBomb();
        checkBossProgression();
        checkDifficultyClock();
        System.out.println("Game core checks passed.");
    }

    private static void checkFirstSpawnAndShot() {
        for (Difficulty mode : Difficulty.values()) {
            GameEngine game = new GameEngine(mode, 0);
            require(game.snapshot().hp() == 100, "Initial life");
            for (int i = 0; i < 9; i++) {
                game.step();
            }
            require(game.snapshot().sprites().size() == 1, "No spawn or shots before tick 10");
            game.step();
            require(count(game.snapshot(), SpriteType.HERO_BULLET) == 1, "One initial hero shot");
            require(count(game.snapshot(), SpriteType.ELITE_PLUS) == 1, "Seeded initial enemy");
            require(count(game.snapshot(), SpriteType.ENEMY_BULLET) == 2, "Elite Plus fires twice");
        }
    }

    private static void checkIndependentMatches() {
        GameEngine first = new GameEngine(Difficulty.HARD, 1234);
        GameEngine second = new GameEngine(Difficulty.HARD, 1234);
        GameSnapshot initial = first.snapshot();
        first.moveHero(-100, 1000);
        require(hero(first.snapshot()).x() == SpriteType.HERO.getWidth() / 2, "Left clamp");
        require(hero(first.snapshot()).y() == Playfield.HEIGHT - 42, "Bottom clamp");
        require(initial.equals(second.snapshot()), "Movement belongs to one match");
        require(hero(initial).x() == Playfield.WIDTH / 2, "Snapshot stays unchanged");
        first.moveHero(hero(initial).x(), hero(initial).y());
        for (int i = 0; i < 1500; i++) {
            float x = 80 + (i * 3) % 350;
            first.moveHero(x, 730);
            second.moveHero(x, 730);
            require(first.step().equals(second.step()), "Seeded events at tick " + i);
            require(first.snapshot().equals(second.snapshot()), "Seeded state at tick " + i);
        }
    }

    private static void checkGameOver() {
        GameEngine game = new GameEngine(Difficulty.EASY, 0);
        for (int i = 0; i < 10; i++) {
            game.step();
        }

        GameSnapshot.Sprite enemy = game.snapshot().sprites().stream()
                .filter(sprite -> sprite.type() == SpriteType.ELITE_PLUS)
                .findFirst().orElseThrow();
        game.moveHero(enemy.x(), enemy.y());
        List<GameEvent> events = game.step();
        require(events.contains(GameEvent.GAME_OVER), "Aircraft collision ends the match");
        GameSnapshot end = game.snapshot();
        require(end.gameOver() && end.hp() == 0, "Final state");
        game.moveHero(350, 500);
        require(game.step().isEmpty() && game.snapshot().equals(end), "Game over reported once");
    }

    private static void checkFreezeClockAndBomb() {
        EliteProEnemy elite = new EliteProEnemy(100, 100, 4, 8, 60);
        elite.onFreezePicked();
        require(elite.getFreezed() && elite.getSpeedX() == 2 && elite.getSpeedY() == 4,
                "Elite Pro slows down");
        for (int tick = 1; tick < Playfield.ticksForSeconds(5); tick++) {
            elite.advanceStatus();
        }
        require(elite.getFreezed(), "Freeze lasts for the full duration");
        elite.advanceStatus();
        require(!elite.getFreezed() && elite.getSpeedX() == 4 && elite.getSpeedY() == 8,
                "Freeze restores original speed");

        MobEnemy mob = new MobEnemy(100, 100, 0, 5, 30);
        mob.onFreezePicked();
        for (int tick = 0; tick < Playfield.ticksForSeconds(10); tick++) {
            mob.advanceStatus();
        }
        require(mob.getFreezed() && mob.getSpeedY() == 0, "Mob freeze is permanent");

        EnemyBullet bullet = new EnemyBullet(100, 100, 0, 5, 20);
        BombTrigger bomb = new BombTrigger();
        bomb.addResponders(mob);
        bomb.addResponders(elite);
        bomb.addResponders(bullet);
        bomb.trigger();
        require(mob.notValid() && bullet.notValid() && elite.getHp() == 30,
                "Bomb preserves per-entity behavior");
    }

    private static void checkBossProgression() {
        Random mobLane = new Random() {
            @Override
            public double nextDouble() {
                return 0.30;
            }
        };

        GameEngine easy = new GameEngine(Difficulty.EASY, mobLane);
        GameEngine normal = new GameEngine(Difficulty.NORMAL, mobLane);
        int mobX = (int) (0.30 * (Playfield.WIDTH - SpriteType.MOB.getWidth()));
        easy.moveHero(mobX, 680);
        normal.moveHero(mobX, 680);
        boolean bossEntered = false;
        for (int i = 0; i < 500; i++) {
            require(!easy.step().contains(GameEvent.BOSS_ENTERED), "Easy never spawns a boss");
            bossEntered |= normal.step().contains(GameEvent.BOSS_ENTERED);
            if (bossEntered) {
                break;
            }
        }
        require(easy.snapshot().score() >= 100, "Easy reaches the boss score threshold");
        require(bossEntered && normal.snapshot().score() >= 100, "Normal spawns a boss at 100");
        require(count(normal.snapshot(), SpriteType.BOSS) == 1, "Only one active boss");
    }

    private static void checkDifficultyClock() {
        for (Difficulty mode : Difficulty.values()) {
            Random mobLane = new Random(0) {
                @Override
                public double nextDouble() {
                    return 0.30;
                }
            };
            GameEngine game = new GameEngine(mode, mobLane);
            game.moveHero(450, 680);
            int nextShotTick = Playfield.ticksForSeconds(20) + (mode == Difficulty.HARD ? 9 : 10);
            for (int tick = 1; tick <= nextShotTick; tick++) {
                game.step();
                if (tick > Playfield.ticksForSeconds(20)) {
                    boolean newShot = game.snapshot().sprites().stream()
                            .anyMatch(sprite -> sprite.type() == SpriteType.HERO_BULLET
                                    && sprite.x() == 450 && sprite.y() == 673);
                    require(newShot == (tick == nextShotTick), "Shot cadence at tick " + tick + " in " + mode);
                }
            }
        }
    }

    private static GameSnapshot.Sprite hero(GameSnapshot snapshot) {
        return snapshot.sprites().get(snapshot.sprites().size() - 1);
    }

    private static long count(GameSnapshot snapshot, SpriteType type) {
        return snapshot.sprites().stream().filter(sprite -> sprite.type() == type).count();
    }

    private static void require(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError(description);
        }
    }
}
