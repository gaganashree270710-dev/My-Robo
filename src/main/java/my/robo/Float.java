package my.robo;
import android.app.*;
import android.app.usage.*;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.PixelFormat;
import android.os.*;
import android.view.*;

public class Float extends Service {
    Bot bot;
    String top, home = "";
    final Handler h = new Handler(Looper.getMainLooper());
    public IBinder onBind(Intent i) { return null; }

    final Runnable watch = new Runnable() {
        public void run() {
            long now = System.currentTimeMillis();
            UsageEvents ev = getSystemService(UsageStatsManager.class).queryEvents(now - 60000, now);
            UsageEvents.Event e = new UsageEvents.Event();
            while (ev != null && ev.hasNextEvent()) {
                ev.getNextEvent(e);
                if (e.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND) top = e.getPackageName();
            }
            int v = top.equals(home) ? View.VISIBLE : View.GONE;
            if (bot.getVisibility() != v) bot.setVisibility(v);
            h.postDelayed(this, 700);
        }
    };

    public void onCreate() {
        NotificationManager n = getSystemService(NotificationManager.class);
        n.createNotificationChannel(new NotificationChannel("robo", "Robot", NotificationManager.IMPORTANCE_LOW));
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, Main.class), PendingIntent.FLAG_IMMUTABLE);
        startForeground(1, new Notification.Builder(this, "robo").setSmallIcon(android.R.drawable.star_on)
                .setContentTitle("Robot is on. Tap to change or hide.").setContentIntent(open).build());
        WindowManager w = getSystemService(WindowManager.class);
        int k = 250 + 150 * getSharedPreferences("robo", 0).getInt("size", 1);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(k, k * 6 / 5,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        bot = new Bot(this);
        bot.drag = (dx, dy) -> { lp.x += dx; lp.y += dy; w.updateViewLayout(bot, lp); };
        w.addView(bot, lp);
        ResolveInfo r = getPackageManager().resolveActivity(
                new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 65536);
        if (r != null) home = r.activityInfo.packageName;
        top = home;
        h.post(watch);
    }

    public void onDestroy() {
        h.removeCallbacks(watch);
        getSystemService(WindowManager.class).removeView(bot);
    }
}
