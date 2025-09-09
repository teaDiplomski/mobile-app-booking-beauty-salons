package hr.tvz.teatech.ui.widgets;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class FireworksView extends View {

    private static final int MAX_PARTICLES_PER_POP = 80;
    private static final float PARTICLE_SPEED_MIN = 250f;   
    private static final float PARTICLE_SPEED_MAX = 700f;   
    private static final float GRAVITY = 600f;              
    private static final float START_ALPHA = 1.0f;
    private static final float END_ALPHA = 0.0f;
    private static final float PARTICLE_LIFETIME = 1.2f;    
    private static final float PARTICLE_RADIUS_MIN = 3f;
    private static final float PARTICLE_RADIUS_MAX = 7f;
    private static final float TRAIL_SHRINK = 0.985f;

    private final Random random = new Random();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Particle> particles = new ArrayList<>();

    private long lastFrameNs = 0L;
    private boolean running = false;

    public FireworksView(Context ctx) { super(ctx); init(); }
    public FireworksView(Context ctx, @Nullable AttributeSet attrs) { super(ctx, attrs); init(); }
    public FireworksView(Context ctx, @Nullable AttributeSet attrs, int defStyle) { super(ctx, attrs, defStyle); init(); }

    private void init() {
        setClickable(false);
        setWillNotDraw(false);
    }

    public void pop(float x, float y) {
        int count = 50 + random.nextInt(MAX_PARTICLES_PER_POP - 49);
        float hueShift = random.nextFloat();
        for (int i = 0; i < count; i++) {
            float angle = (float) (i * (2 * Math.PI / count) + randomRange(-0.2f, 0.2f));
            float speed = randomRange(PARTICLE_SPEED_MIN, PARTICLE_SPEED_MAX);
            float vx = (float) (Math.cos(angle) * speed);
            float vy = (float) (Math.sin(angle) * speed);

            int color = hsvRainbow((hueShift + i / (float) count) % 1f, 0.85f, 1f, 255);
            particles.add(new Particle(x, y, vx, vy, color,
                    randomRange(PARTICLE_RADIUS_MIN, PARTICLE_RADIUS_MAX), PARTICLE_LIFETIME));
        }
        startIfNeeded();
    }

    public void popCenter() {
        post(() -> pop(getWidth() / 2f, getHeight() / 2f));
    }

    private boolean touchToPopEnabled = false;
    public void setTouchToPopEnabled(boolean enabled) { this.touchToPopEnabled = enabled; }

    @Override
    public boolean onTouchEvent(android.view.MotionEvent event) {
        if (touchToPopEnabled && event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
            pop(event.getX(), event.getY());
            performClick();
            return true;
        }
        return false;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final long now = System.nanoTime();
        if (lastFrameNs == 0L) lastFrameNs = now;
        float dt = (now - lastFrameNs) / 1_000_000_000f; 
        lastFrameNs = now;

        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.life -= dt;
            if (p.life <= 0f) { it.remove(); continue; }

            p.vy += GRAVITY * dt;
            p.pos.x += p.vx * dt;
            p.pos.y += p.vy * dt;

            float t = 1f - (p.life / p.maxLife);
            int alpha = (int) (lerp(START_ALPHA, END_ALPHA, t) * 255);
            paint.setColor((p.color & 0x00FFFFFF) | (alpha << 24));

            canvas.drawCircle(p.pos.x, p.pos.y, p.radius, paint);

            p.radius *= TRAIL_SHRINK;
        }

        if (running) {
            if (particles.isEmpty()) {
                running = false;
                lastFrameNs = 0L;
                return;
            }
            postInvalidateOnAnimation();
        }
    }

    private void startIfNeeded() {
        if (!running) {
            running = true;
            lastFrameNs = 0L;
            postInvalidateOnAnimation();
        }
    }

    private float randomRange(float min, float max) { return min + random.nextFloat() * (max - min); }

    private float lerp(float a, float b, float t) { return a + t * (b - a); }

    private int hsvRainbow(float h01, float s, float v, int alpha) {
        float[] hsv = new float[]{h01 * 360f, s, v};
        int baseColor = Color.HSVToColor(hsv);
        return (alpha << 24) | (baseColor & 0x00FFFFFF);
    }

    private static class Particle {
        final PointF pos = new PointF();
        float vx, vy;
        final int color;
        float radius;
        float life, maxLife;

        Particle(float x, float y, float vx, float vy, int color, float radius, float life) {
            this.pos.set(x, y);
            this.vx = vx;
            this.vy = vy;
            this.color = color;
            this.radius = radius;
            this.life = life;
            this.maxLife = life;
        }
    }
}
