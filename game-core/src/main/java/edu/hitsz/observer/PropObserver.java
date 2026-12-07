package edu.hitsz.observer;

public interface PropObserver {
    boolean notValid();
    abstract void onBombPicked();
    abstract void onFreezePicked();
}
