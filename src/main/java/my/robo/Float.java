package my.robo;
import android.app.*;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.WindowManager;

public class Float extends Service {
    Bot bot;
    public IBinder onBind(Intent i) { return null; }

    public void onCreate() {
        NotificationManager n = getSystemService(NotificationManager.class);
        n.createNotificationChannel(new NotificationChannel("robo", "Robot", NotificationManager.IMPORTANCE_LOW));
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, Main.class), PendingIntent.FLAG_IMMUTABLE);
        startForeground(1, new Notification.Builder(this, "robo").setSmallIcon(android.R.drawable.star_on)
                .setContentTitle("Robot is here. Tap to change or hide.").setContentIntent(open).build());
        WindowManager w = getSystemService(WindowManager.class);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(400, 480,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        bot = new Bot(this);
        bot.drag = (dx, dy) -> { lp.x += dx; lp.y += dy; w.updateViewLayout(bot, lp); };
        w.addView(bot, lp);
    }

    public void onDestroy() { getSystemService(WindowManager.class).removeView(bot); }
}
