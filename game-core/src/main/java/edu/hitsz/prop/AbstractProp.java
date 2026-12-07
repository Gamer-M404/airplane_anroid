package edu.hitsz.prop;

import edu.hitsz.core.Playfield;
import edu.hitsz.basic.AbstractFlyingObject;

public abstract class AbstractProp extends AbstractFlyingObject {
    public AbstractProp(int locationX, int locationY, int speedX, int speedY){
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void forward() {
        locationX += speedX;
        locationY += speedY;
        if (locationX <= 0 || locationX >= Playfield.WIDTH) {
            // 横向超出边界后反向
            speedX = -speedX;
        }
        if(locationY <=0 || locationY >= Playfield.HEIGHT){
            speedY = -speedY;
        }
    }
}

