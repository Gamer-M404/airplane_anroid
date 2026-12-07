package edu.hitsz.aircraftwar;
import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import edu.hitsz.core.SpriteType;
public final class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ImageManager images = new ImageManager(getApplicationContext());
        FrameLayout layout = new FrameLayout(this);
        ImageView background = new ImageView(this);
        background.setImageBitmap(images.background);
        background.setScaleType(ImageView.ScaleType.FIT_XY);
        layout.addView(background, new FrameLayout.LayoutParams(-1, -1));
        ImageView hero = new ImageView(this);
        hero.setImageBitmap(images.get(SpriteType.HERO));
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(100, 83, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        params.bottomMargin = 40;
        layout.addView(hero, params);
        setContentView(layout);
    }
}
