package edu.hitsz.core;

public final class Playfield {
    public static final int WIDTH = 512;
    public static final int HEIGHT = 768;
    public static final int STEP_MILLIS = 40;

    private Playfield() {}

    public static int ticksForSeconds(int seconds) {
        return seconds * (1000 / STEP_MILLIS);
    }
}
