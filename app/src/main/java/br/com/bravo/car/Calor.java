package br.com.bravo.car;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.BatteryManager;
import android.provider.Settings;

/**
 * Vigia a temperatura da bateria (sensor interno). Funciona mesmo com outro app por cima,
 * porque o painel (tela de início) continua vivo por trás.
 * - 45 °C ou mais: aviso que aparece por cima de tudo e brilho da tela reduzido (menos calor).
 * - Abaixo de 42 °C: some o aviso e o brilho volta ao que era.
 */
final class Calor extends BroadcastReceiver {
    static final int QUENTE = 45, NORMAL = 42;
    private static final String CANAL = "calor";
    private static final int AVISO = 45;

    private final Context ctx;
    private final SharedPreferences p;
    private int graus = 0;

    Calor(Context c) {
        ctx = c.getApplicationContext();
        p = ctx.getSharedPreferences("calor", Context.MODE_PRIVATE);
    }

    void ligar() {
        Intent atual = ctx.registerReceiver(this, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (atual != null) onReceive(ctx, atual);
    }

    void desligar() {
        try { ctx.unregisterReceiver(this); } catch (Exception ignored) { }
    }

    /** Temperatura atual da bateria em °C. */
    int graus() { return graus; }

    boolean quente() { return p.getBoolean("quente", false); }

    @Override
    public void onReceive(Context c, Intent i) {
        graus = i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10;
        if (graus >= QUENTE && !quente()) esquentou();
        else if (graus < NORMAL && quente()) esfriou();
    }

    private void esquentou() {
        p.edit().putBoolean("quente", true).apply();
        // guarda o brilho do usuário e baixa
        try {
            p.edit().putInt("modo", Settings.System.getInt(ctx.getContentResolver(),
                            Settings.System.SCREEN_BRIGHTNESS_MODE))
                    .putInt("brilho", Settings.System.getInt(ctx.getContentResolver(),
                            Settings.System.SCREEN_BRIGHTNESS)).apply();
            if (Settings.System.canWrite(ctx)) {
                Settings.System.putInt(ctx.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS_MODE,
                        Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
                Settings.System.putInt(ctx.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, 50);
            }
        } catch (Exception ignored) { }

        NotificationManager nm = ctx.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CANAL, "Celular quente",
                NotificationManager.IMPORTANCE_HIGH));
        Notification n = new Notification.Builder(ctx, CANAL)
                .setSmallIcon(android.R.drawable.stat_sys_warning)
                .setContentTitle("Celular quente: " + graus + " °C")
                .setContentText("Brilho reduzido. Se puder, tire do sol ou ligue o ar.")
                .setOngoing(true)
                .build();
        nm.notify(AVISO, n);
    }

    private void esfriou() {
        p.edit().putBoolean("quente", false).apply();
        try {
            if (Settings.System.canWrite(ctx) && p.contains("modo")) {
                Settings.System.putInt(ctx.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS,
                        p.getInt("brilho", 128));
                Settings.System.putInt(ctx.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS_MODE,
                        p.getInt("modo", Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC));
            }
        } catch (Exception ignored) { }
        ctx.getSystemService(NotificationManager.class).cancel(AVISO);
    }
}
