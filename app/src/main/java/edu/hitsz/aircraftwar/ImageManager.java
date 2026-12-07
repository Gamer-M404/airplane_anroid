package edu.hitsz.aircraftwar;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import edu.hitsz.core.SpriteType;
import java.util.EnumMap;

/** Loaded once per view, never decoded inside the drawing loop. */
final class ImageManager {
    final Bitmap background;
    private final EnumMap<SpriteType, Bitmap> sprites = new EnumMap<>(SpriteType.class);
    ImageManager(Context context) {
        background = load(context, R.drawable.bg);
        int[] ids = {R.drawable.hero, R.drawable.mob, R.drawable.elite, R.drawable.elite_plus,
            R.drawable.elite_pro, R.drawable.boss, R.drawable.bullet_hero, R.drawable.bullet_enemy,
            R.drawable.prop_blood, R.drawable.prop_bomb, R.drawable.prop_bullet,
            R.drawable.prop_bullet_plus, R.drawable.prop_freeze};
        SpriteType[] types = SpriteType.values();
        if (ids.length != types.length) throw new IllegalStateException("Sprite mapping incomplete");
        for (int i = 0; i < types.length; i++) sprites.put(types[i], load(context, ids[i]));
    }
    Bitmap get(SpriteType type) { return sprites.get(type); }
    private static Bitmap load(Context context, int id) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), id, options);
        if (bitmap == null) throw new IllegalStateException("Cannot decode resource " + id);
        return bitmap;
    }
}
