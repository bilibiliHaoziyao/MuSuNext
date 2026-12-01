package org.musu.next.magica;

import static org.musu.next.magica.AppZygotePreload.TAG;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import org.musu.next.ui.util.KsuCliKt;

public class BootCompletedReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) {
            return;
        }
        var action = intent.getAction();
        if (!Intent.ACTION_LOCKED_BOOT_COMPLETED.equals(action)
                && !Intent.ACTION_BOOT_COMPLETED.equals(action)
                && !"org.musu.next.magica.LAUNCH".equals(action)) {
            return;
        }
        // Determining the root state spawns `su`, which can block for as long as the grant prompt
        // is on screen. A receiver has a few seconds and must never block its main thread on that,
        // so the whole check runs on a worker thread via goAsync().
        final var pending = goAsync();
        new Thread(() -> {
            try {
                if (KsuCliKt.queryRootAvailable()) {
                    return;
                }
                context.startService(new Intent(context, MagicaService.class));
                Log.i(TAG, "MagicaService started from boot action: " + action);
            } catch (Throwable e) {
                Log.e(TAG, "Failed to start MagicaService from boot action: " + action, e);
            } finally {
                pending.finish();
            }
        }, "magica-boot-check").start();
    }
}
