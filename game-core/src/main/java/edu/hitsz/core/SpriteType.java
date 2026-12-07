package edu.hitsz.core;

/** Original sprite sizes in logical coordinates, independent of display density. */
public enum SpriteType {
    HERO(100, 83),
    MOB(75, 50),
    ELITE(105, 68),
    ELITE_PLUS(105, 68),
    ELITE_PRO(100, 83),
    BOSS(300, 200),
    HERO_BULLET(10, 25),
    ENEMY_BULLET(10, 18),
    BLOOD(33, 30),
    BOMB(34, 34),
    BULLET(35, 33),
    BULLET_PLUS(34, 34),
    FREEZE(35, 35);

    private final int width;
    private final int height;

    SpriteType(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
