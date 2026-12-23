package my.robo;
import android.app.Activity;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;

public class Main extends Activity {
    int part = 0;
    final String[] keys = {"body", "accent", "back"};
    final float[] hsv = new float[3];
    SharedPreferences p;
    Bot preview;
    SeekBar[] bars = new SeekBar[4];
    boolean loading;

    public void onCreate(Bundle b) {
        super.onCreate(b);
        p = getSharedPreferences("robo", 0);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(1);
        l.setPadding(40, 40, 40, 40);
        preview = new Bot(this);
        l.addView(preview, 500, 600);
        EditText name = new EditText(this);
        name.setText(p.getString("name", "Robo"));
        l.addView(name);
        String[] parts = {"Body color", "Face and trim color", "Background color"};
        for (int i = 0; i < 3; i++) {
            int n = i;
            button(l, parts[i], () -> { part = n; load(); });
        }
        String[] labels = {"Color", "Strength", "Brightness", "Solid (background: left = see-through)"};
        for (int i = 0; i < 4; i++) {
            TextView t = new TextView(this);
            t.setText(labels[i]);
            l.addView(t);
            bars[i] = new SeekBar(this);
            bars[i].setMax(i == 0 ? 360 : 255);
            bars[i].setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar s, int v, boolean user) { if (!loading) save(); }
                public void onStartTrackingTouch(SeekBar s) {}
                public void onStopTrackingTouch(SeekBar s) {}
            });
            l.addView(bars[i]);
        }
        button(l, "Show my robot", () -> {
            p.edit().putString("name", name.getText().toString()).apply();
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
                return;
            }
            stopService(new Intent(this, Float.class));
            startForegroundService(new Intent(this, Float.class));
            moveTaskToBack(true);
        });
        button(l, "Hide robot", () -> stopService(new Intent(this, Float.class)));
        ScrollView s = new ScrollView(this);
        s.addView(l);
        setContentView(s);
        load();
    }

    void button(LinearLayout l, String text, Runnable r) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(v -> r.run());
        l.addView(b);
    }

    void load() {
        loading = true;
        int c = Bot.color(p, keys[part]);
        Color.colorToHSV(c, hsv);
        bars[0].setProgress((int) hsv[0]);
        bars[1].setProgress((int) (hsv[1] * 255));
        bars[2].setProgress((int) (hsv[2] * 255));
        bars[3].setProgress(Color.alpha(c));
        loading = false;
    }

    void save() {
        hsv[0] = bars[0].getProgress();
        hsv[1] = bars[1].getProgress() / 255f;
        hsv[2] = bars[2].getProgress() / 255f;
        p.edit().putInt(keys[part], Color.HSVToColor(bars[3].getProgress(), hsv)).apply();
        preview.invalidate();
    }
}
