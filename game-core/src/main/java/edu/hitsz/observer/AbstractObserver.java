package edu.hitsz.observer;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractObserver {
    protected List<PropObserver> responders = new ArrayList<>();
    public void addResponders(PropObserver responder){
        this.responders.add(responder);
    }

    public void removeInactiveResponders() {
        responders.removeIf(PropObserver::notValid);
    }

    public abstract void notifyResponders();
    public abstract void trigger();
}
