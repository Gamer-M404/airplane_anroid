package edu.hitsz.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Read-only view of a single tick. Sprite positions are their centers. */
public record GameSnapshot(
        int score,
        int hp,
        int maxHp,
        boolean gameOver,
        List<Sprite> sprites
) {
    public GameSnapshot {
        sprites = Collections.unmodifiableList(new ArrayList<>(sprites));
    }

    public record Sprite(SpriteType type, int x, int y) {}
}
