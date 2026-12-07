package edu.hitsz.aircraftwar;

import android.app.Activity;
import android.os.Bundle;

public final class MainActivity extends Activity {
    private BaseGame game;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        game = new BaseGame(this);
        setContentView(game);
        game.setOnApplyWindowInsetsListener((view, insets) -> {
            android.graphics.Insets bars = insets.getInsets(android.view.WindowInsets.Type.systemBars() | android.view.WindowInsets.Type.displayCutout());
            game.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }
    @Override protected void onResume() { super.onResume(); game.resumeGame(); }
    @Override protected void onPause() { game.pauseGame(); super.onPause(); }
}
