package ch.masiroj.tv;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Startet die Bildschirm-App automatisch, sobald die TV-Box eingeschaltet wird. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Intent i = new Intent(context, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        try { context.startActivity(i); } catch (Exception ignored) { }
    }
}
