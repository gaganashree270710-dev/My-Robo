package my.robo;
import android.content.*;
import android.graphics.*;
import android.view.*;

public class Bot extends View {
    interface Drag { void move(int dx, int dy); }
    Drag drag;
    final Paint p = new Paint(1);
    final SharedPreferences s;
    String mood = "calm";
    float downX, downY, lastX, lastY;
    long downTime, spinStart;
    int pokes;
    final Runnable calm = () -> { mood = "calm"; pokes = 0; invalidate(); };

    Bot(Context c) { super(c); s = c.getSharedPreferences("robo", 0); }

    static int color(SharedPreferences s, String key) {
        return s.getInt(key, key.equals("body") ? 0xFFFFC48C : key.equals("accent") ? 0xFF3DF5A6 : 0x00222244);
    }

    void box(Canvas c, int col, float l, float t, float r, float b, float round) {
        p.setColor(col);
        c.drawRoundRect(l, t, r, b, round, round, p);
    }

    protected void onDraw(Canvas c) {
        c.scale(getWidth() / 400f, getWidth() / 400f);
        int body = color(s, "body"), trim = color(s, "accent");
        box(c, color(s, "back"), 0, 0, 400, 480, 60);
        long spin = System.currentTimeMillis() - spinStart;
        if (spin < 800) { c.rotate(spin * 0.45f, 200, 240); postInvalidateOnAnimation(); }
        box(c, trim, 194, 30, 206, 90, 6);
        box(c, trim, 180, 15, 220, 55, 8);
        box(c, body, 70, 75, 330, 270, 35);
        box(c, 0xFF101020, 95, 100, 305, 245, 15);
        float h = mood.equals("happy") || mood.equals("hug") ? 12 : mood.equals("sad") ? 22 : 55;
        float top = mood.equals("sad") ? 165 : 135;
        box(c, trim, 130, top, 170, top + h, 4);
        box(c, trim, 230, top, 270, top + h, 4);
        if (mood.equals("happy") || mood.equals("hug")) box(c, trim, 175, 200, 225, 225, 12);
        else box(c, trim, 180, mood.equals("sad") ? 220 : 210, 220, mood.equals("sad") ? 228 : 218, 2);
        box(c, body, 110, 285, 290, 420, 25);
        float arm = mood.equals("happy") ? -50 : 0;
        float in = mood.equals("hug") ? 55 : 0;
        box(c, trim, 60 + in, 300 + arm, 100 + in, 380 + arm, 18);
        box(c, trim, 300 - in, 300 + arm, 340 - in, 380 + arm, 18);
        box(c, trim, 135, 420, 180, 450, 8);
        box(c, trim, 220, 420, 265, 450, 8);
        p.setColor(0xFFFFFFFF);
        p.setShadowLayer(4, 0, 0, 0xFF000000);
        p.setTextSize(28);
        p.setTextAlign(Paint.Align.CENTER);
        c.drawText(s.getString("name", "Robo"), 200, 475, p);
        p.clearShadowLayer();
    }

    public boolean onTouchEvent(MotionEvent e) {
        float x = e.getRawX(), y = e.getRawY();
        if (e.getAction() == MotionEvent.ACTION_DOWN) {
            getParent().requestDisallowInterceptTouchEvent(true);
            downX = lastX = x; downY = lastY = y; downTime = e.getEventTime();
        } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
            if (drag != null && e.getEventTime() - downTime > 250) drag.move((int) (x - lastX), (int) (y - lastY));
            lastX = x; lastY = y;
        } else if (e.getAction() == MotionEvent.ACTION_UP) {
            float dx = Math.abs(x - downX), dy = Math.abs(y - downY);
            long held = e.getEventTime() - downTime;
            if (held < 300 && dx > 100) spinStart = System.currentTimeMillis();
            else if (held > 600 && dx < 30 && dy < 30) mood = "hug";
            else if (e.getY() < getHeight() * 0.6f) mood = "happy";
            else mood = ++pokes > 4 ? "sad" : "happy";
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            invalidate();
            removeCallbacks(calm);
            postDelayed(calm, 2500);
        }
        return true;
    }
}
