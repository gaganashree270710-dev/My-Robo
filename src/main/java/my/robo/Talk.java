package my.robo;
import android.app.Activity;
import android.content.*;
import android.content.pm.ResolveInfo;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract.CommonDataKinds.Phone;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.telephony.SmsManager;
import android.widget.Toast;

public class Talk extends Activity {
    final String[] need = {"android.permission.READ_CONTACTS", "android.permission.CALL_PHONE", "android.permission.SEND_SMS"};

    public void onCreate(Bundle b) {
        super.onCreate(b);
        if (b != null) return;
        for (String n : need)
            if (checkSelfPermission(n) != 0) { requestPermissions(need, 2); return; }
        listen();
    }

    public void onRequestPermissionsResult(int q, String[] p, int[] r) { listen(); }

    void listen() {
        try {
            startActivityForResult(new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM), 1);
        } catch (Exception e) { say("Voice typing isn't available"); finish(); }
    }

    protected void onActivityResult(int q, int r, Intent d) {
        if (r == RESULT_OK && d != null)
            react(d.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS).get(0));
        finish();
    }

    void react(String said) {
        String t = said.toLowerCase(), mood = "happy";
        if (t.matches(".*(want to die|kill myself|hurt myself|suicid).*")) {
            mood = "hug";
            say("You matter. Please call someone you trust or emergency services now.");
            go(new Intent(Intent.ACTION_DIAL));
        } else if (t.matches("(sit|stand|turn|wave|fold)\\b.*")) mood = t.split(" ")[0];
        else if (t.startsWith("open ")) open(t.substring(5));
        else if (t.equals("call")) go(new Intent(Intent.ACTION_DIAL));
        else if (t.startsWith("call ")) call(t.substring(5).replaceFirst("^my ", ""));
        else if (t.startsWith("text ")) text(said.substring(5));
        else if (t.contains("photo") || t.contains("selfie")) go(new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA));
        else if (t.startsWith("search ")) go(new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/search?q=" + Uri.encode(t.substring(7)))));
        else if (t.matches(".*(sad|cry|lonely|tired|angry|stress|scared|bad|not happy).*")) mood = "hug";
        getSharedPreferences("robo", 0).edit().putString("heard", mood)
                .putLong("heardAt", System.currentTimeMillis()).apply();
    }

    String[] find(String name) {
        for (String n : need)
            if (checkSelfPermission(n) != 0) { say("Please allow Contacts, Phone and SMS for My Robo"); return null; }
        String number = null, found = null;
        boolean exact = false, many = false;
        Cursor c = getContentResolver().query(Uri.withAppendedPath(Phone.CONTENT_FILTER_URI, Uri.encode(name)),
                new String[]{Phone.DISPLAY_NAME, Phone.NUMBER}, null, null, Phone.IS_SUPER_PRIMARY + " DESC");
        while (c != null && c.moveToNext()) {
            String who = c.getString(0);
            if (!exact && who.equalsIgnoreCase(name)) { exact = true; found = who; number = c.getString(1); }
            else if (found == null) { found = who; number = c.getString(1); }
            else if (!who.equals(found)) many = true;
        }
        if (c != null) c.close();
        if (number == null) say("No contact called " + name);
        else if (many && !exact) say("More than one match. Say the full name.");
        else return new String[]{found, number};
        return null;
    }

    void call(String name) {
        String[] who = find(name);
        if (who == null) return;
        say("Calling " + who[0]);
        go(new Intent(Intent.ACTION_CALL, Uri.fromParts("tel", who[1], null)));
    }

    void text(String words) {
        String[] parts = words.split("(?i) say(ing)? ", 2);
        if (parts.length < 2) { say("Say: text Mom say hello"); return; }
        String[] who = find(parts[0].replaceFirst("(?i)^my ", ""));
        if (who == null) return;
        try {
            SmsManager sms = SmsManager.getDefault();
            sms.sendMultipartTextMessage(who[1], null, sms.divideMessage(parts[1]), null, null);
            say("Sending to " + who[0] + ": " + parts[1]);
        } catch (Exception e) { say("I couldn't send that text"); }
    }

    void open(String name) {
        Intent all = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo i : getPackageManager().queryIntentActivities(all, 0))
            if (i.loadLabel(getPackageManager()).toString().toLowerCase().contains(name)) {
                go(getPackageManager().getLaunchIntentForPackage(i.activityInfo.packageName));
                return;
            }
        say("I couldn't find " + name);
    }

    void go(Intent i) {
        try { startActivity(i); } catch (Exception e) { say("I couldn't open that"); }
    }

    void say(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}
