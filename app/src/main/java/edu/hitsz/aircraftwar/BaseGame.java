package edu.hitsz.aircraftwar;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import edu.hitsz.core.*;

/** One worker owns simulation and Canvas. Main-thread input is a single pending position. */
public final class BaseGame extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    private final Object inputLock = new Object();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF destination = new RectF();
    private final GameEngine engine = new GameEngine(Difficulty.EASY);
    private volatile boolean running;
    private boolean resumed;
    private boolean surfaceReady;
    private Thread worker;
    private ImageManager images;
    private int pointerId = -1;
    private float pendingX, pendingY;
    private boolean pendingMove;
    private int backgroundOffset;

    public BaseGame(Context context) {
        super(context);
        getHolder().addCallback(this);
        setFocusable(true);
        setContentDescription("飞机大战游戏，拖动手指移动英雄机");
    }
    public void resumeGame() { resumed = true; startIfReady(); }
    public void pauseGame() { resumed = false; stopWorker(); clearInput(); }
    @Override public void surfaceCreated(SurfaceHolder holder) {
        if (images == null) images = new ImageManager(getContext().getApplicationContext());
        surfaceReady = true;
        startIfReady();
    }
    @Override public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        // Each frame reads the actual Canvas dimensions; touch uses the matching view dimensions.
    }
    @Override public void surfaceDestroyed(SurfaceHolder holder) {
        surfaceReady = false;
        stopWorker();
        clearInput();
    }
    private void startIfReady() {
        if (!resumed || !surfaceReady || worker != null) return;
        running = true;
        worker = new Thread(this, "AircraftWar-render");
        worker.start();
    }
    private void stopWorker() {
        running = false;
        Thread thread = worker;
        if (thread == null) return;
        thread.interrupt();
        boolean interrupted = false;
        while (thread.isAlive()) {
            try { thread.join(); } catch (InterruptedException e) { interrupted = true; }
        }
        worker = null;
        if (interrupted) Thread.currentThread().interrupt();
    }
    @Override public void run() {
        while (running) {
            long start = SystemClock.uptimeMillis();
            synchronized (inputLock) {
                if (pendingMove) { engine.moveHero(pendingX, pendingY); pendingMove = false; }
            }
            engine.step();
            GameSnapshot snapshot = engine.snapshot();
            if (!snapshot.gameOver()) backgroundOffset = (backgroundOffset + 2) % Playfield.HEIGHT;
            Canvas canvas = null;
            try {
                if (!running || !getHolder().getSurface().isValid()) break;
                canvas = getHolder().lockCanvas();
                if (canvas != null) drawFrame(canvas, snapshot);
            } finally {
                if (canvas != null) getHolder().unlockCanvasAndPost(canvas);
            }
            long remaining = Playfield.STEP_MILLIS - (SystemClock.uptimeMillis() - start);
            if (remaining > 0) {
                try { Thread.sleep(remaining); } catch (InterruptedException e) { break; }
            }
        }
    }
    private void drawFrame(Canvas canvas, GameSnapshot snapshot) {
        canvas.drawColor(Color.BLACK);
        float availableWidth = canvas.getWidth() - getPaddingLeft() - getPaddingRight();
        float availableHeight = canvas.getHeight() - getPaddingTop() - getPaddingBottom();
        float scale = Math.min(availableWidth / Playfield.WIDTH, availableHeight / Playfield.HEIGHT);
        if (scale <= 0) return;
        int saved = canvas.save();
        canvas.translate(getPaddingLeft() + (availableWidth - Playfield.WIDTH * scale) / 2,
                getPaddingTop() + (availableHeight - Playfield.HEIGHT * scale) / 2);
        canvas.scale(scale, scale);
        canvas.clipRect(0, 0, Playfield.WIDTH, Playfield.HEIGHT);
        destination.set(0, backgroundOffset - Playfield.HEIGHT, Playfield.WIDTH, backgroundOffset);
        canvas.drawBitmap(images.background, null, destination, paint);
        destination.offset(0, Playfield.HEIGHT);
        canvas.drawBitmap(images.background, null, destination, paint);
        for (GameSnapshot.Sprite sprite : snapshot.sprites()) {
            float halfW = sprite.type().getWidth() / 2f, halfH = sprite.type().getHeight() / 2f;
            destination.set(sprite.x() - halfW, sprite.y() - halfH, sprite.x() + halfW, sprite.y() + halfH);
            canvas.drawBitmap(images.get(sprite.type()), null, destination, paint);
        }
        paint.setColor(Color.WHITE);
        paint.setTextSize(24);
        paint.setShadowLayer(3, 1, 1, Color.BLACK);
        canvas.drawText("SCORE: " + snapshot.score(), 16, 32, paint);
        canvas.drawText("HP: " + snapshot.hp(), 16, 62, paint);
        if (snapshot.gameOver()) {
            paint.setColor(0xAA000000);
            canvas.drawRect(0, 0, Playfield.WIDTH, Playfield.HEIGHT, paint);
            paint.setColor(Color.WHITE);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(40);
            canvas.drawText("GAME OVER", Playfield.WIDTH / 2f, 350, paint);
            paint.setTextSize(24);
            canvas.drawText("SCORE: " + snapshot.score(), Playfield.WIDTH / 2f, 395, paint);
            paint.setTextAlign(Paint.Align.LEFT);
        }
        paint.clearShadowLayer();
        canvas.restoreToCount(saved);
    }
    @Override public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) pointerId = event.getPointerId(0);
        if (action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_UP) {
            pointerId = -1;
            if (action == MotionEvent.ACTION_UP) performClick();
            return true;
        }
        if (action == MotionEvent.ACTION_POINTER_UP && event.getPointerId(event.getActionIndex()) == pointerId) {
            pointerId = -1;
            return true;
        }
        int index = event.findPointerIndex(pointerId);
        if (index < 0) return true;
        float width = getWidth() - getPaddingLeft() - getPaddingRight();
        float height = getHeight() - getPaddingTop() - getPaddingBottom();
        float scale = Math.min(width / Playfield.WIDTH, height / Playfield.HEIGHT);
        if (scale <= 0) return true;
        float x = (event.getX(index) - getPaddingLeft() - (width - Playfield.WIDTH * scale) / 2) / scale;
        float y = (event.getY(index) - getPaddingTop() - (height - Playfield.HEIGHT * scale) / 2) / scale;
        synchronized (inputLock) { pendingX = x; pendingY = y; pendingMove = true; }
        return true;
    }
    private void clearInput() {
        pointerId = -1;
        synchronized (inputLock) { pendingMove = false; }
    }
    @Override public boolean performClick() { super.performClick(); return true; }
}
