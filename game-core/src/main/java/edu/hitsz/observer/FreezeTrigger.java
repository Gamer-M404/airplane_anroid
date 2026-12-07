package edu.hitsz.observer;

public class FreezeTrigger extends AbstractObserver{
    @Override
    public void notifyResponders() {
        for(PropObserver responder : this.responders){
            if (!responder.notValid()) {
                responder.onFreezePicked();
            }
        }
    }

    @Override
    public void trigger() {
        this.notifyResponders();
    }
}
