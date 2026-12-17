package br.com.bravo.car;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInstaller;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Atualização pelo próprio app (só no canal "direto"; a versão da Google Play não tem isto).
 * 1) baixa o aviso versao.json; 2) se houver versão mais nova, pergunta ao usuário;
 * 3) baixa o APK, confere o SHA-256 e 4) pede ao Android para instalar (o Android mostra a
 * confirmação e só aceita se o APK tiver a mesma assinatura do app instalado).
 */
final class Atualizador {
    private Atualizador() { }

    private static final long UM_DIA = 24 * 60 * 60 * 1000L;
    private static final int APK_MAXIMO = 50 * 1024 * 1024;

    interface Resposta { void pronto(Atualizacao.Versao nova, boolean falhou); }

    /** Endereço do aviso: na versão de desenvolvimento, o PC pelo cabo (adb reverse tcp:8099). */
    static String url() {
        return BuildConfig.DEBUG ? "http://localhost:8099/versao.json" : BuildConfig.URL_ATUALIZACAO;
    }

    static boolean ligado() {
        return BuildConfig.ATUALIZADOR && !url().isEmpty();
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("atualizacao", Context.MODE_PRIVATE);
    }

    /** Procura em segundo plano; responde na tela. nova = null quando já está na última versão. */
    static void procurar(Activity a, Resposta r) {
        Handler tela = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            Atualizacao.Versao v = null;
            boolean falhou = false;
            try {
                v = Atualizacao.ler(Clima.baixar(url()), url());
                if (v == null) falhou = true;
                else if (!v.maisNovaQue(BuildConfig.VERSION_CODE)) v = null;
            } catch (Exception e) {
                falhou = true;
            }
            prefs(a).edit().putLong("ultimaBusca", System.currentTimeMillis()).apply();
            Atualizacao.Versao fv = v;
            boolean ff = falhou;
            tela.post(() -> { if (!a.isFinishing()) r.pronto(fv, ff); });
        }).start();
    }

    /** Busca automática: no máximo uma vez por dia, e não insiste numa versão que o usuário adiou. */
    static void procurarSeFazTempo(Activity a) {
        if (!ligado()) return;
        if (System.currentTimeMillis() - prefs(a).getLong("ultimaBusca", 0) < UM_DIA) return;
        procurar(a, (nova, falhou) -> {
            if (nova != null && prefs(a).getInt("adiada", 0) != nova.codigo) oferecer(a, nova);
        });
    }

    /** Botão "Procurar atualização" da engrenagem. */
    static void procurarAgora(Activity a) {
        Toast.makeText(a, "Procurando atualização…", Toast.LENGTH_SHORT).show();
        procurar(a, (nova, falhou) -> {
            if (nova != null) oferecer(a, nova);
            else Toast.makeText(a, falhou ? "Não deu para verificar agora (sem internet?)"
                    : "Você já está na versão mais nova (" + BuildConfig.VERSION_NAME + ")", Toast.LENGTH_LONG).show();
        });
    }

    static void oferecer(Activity a, Atualizacao.Versao v) {
        String texto = "Versão " + v.nome + " (você tem a " + BuildConfig.VERSION_NAME + ")."
                + (v.notas.isEmpty() ? "" : "\n\n" + v.notas)
                + "\n\nSuas configurações continuam.";
        new AlertDialog.Builder(a)
                .setTitle("Nova versão do Bravo Car")
                .setMessage(texto)
                .setPositiveButton("Atualizar", (d, w) -> instalar(a, v))
                .setNegativeButton("Depois", (d, w) -> prefs(a).edit().putInt("adiada", v.codigo).apply())
                .show();
    }

    static void instalar(Activity a, Atualizacao.Versao v) {
        if (!a.getPackageManager().canRequestPackageInstalls()) {
            new AlertDialog.Builder(a)
                    .setTitle("Liberar atualizações")
                    .setMessage("Para o Bravo Car instalar a versão nova, ligue \"Permitir desta fonte\" "
                            + "na tela que vai abrir e depois toque em Atualizar de novo.")
                    .setPositiveButton("Abrir", (d, w) -> a.startActivity(new Intent(
                            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:" + a.getPackageName()))))
                    .setNegativeButton("Agora não", null)
                    .show();
            return;
        }
        Toast.makeText(a, "Baixando a versão " + v.nome + "…", Toast.LENGTH_LONG).show();
        Handler tela = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            String erro = null;
            try {
                File apk = baixarApk(a, v.urlApk);
                String confere;
                try (InputStream in = new FileInputStream(apk)) { confere = Atualizacao.sha256(in); }
                if (!confere.equals(v.sha256)) {
                    //noinspection ResultOfMethodCallIgnored
                    apk.delete();
                    erro = "O arquivo baixado não confere. Nada foi instalado.";
                } else {
                    entregarAoAndroid(a, apk);
                }
            } catch (Exception e) {
                erro = "Não deu para baixar a atualização. Tente de novo mais tarde.";
            }
            String fe = erro;
            if (fe != null) tela.post(() -> Toast.makeText(a, fe, Toast.LENGTH_LONG).show());
        }).start();
    }

    private static File baixarApk(Context c, String endereco) throws Exception {
        File pasta = new File(c.getCacheDir(), "atualizacao");
        //noinspection ResultOfMethodCallIgnored
        pasta.mkdirs();
        File destino = new File(pasta, "novo.apk");
        HttpURLConnection con = (HttpURLConnection) new URL(endereco).openConnection();
        con.setConnectTimeout(15000);
        con.setReadTimeout(30000);
        con.setInstanceFollowRedirects(true);
        try (InputStream in = con.getInputStream(); OutputStream out = new FileOutputStream(destino)) {
            byte[] buf = new byte[16384];
            int n, total = 0;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > APK_MAXIMO) throw new java.io.IOException("grande demais");
                out.write(buf, 0, n);
            }
        } finally {
            con.disconnect();
        }
        return destino;
    }

    private static void entregarAoAndroid(Context c, File apk) throws Exception {
        PackageInstaller pi = c.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params =
                new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(c.getPackageName());
        int id = pi.createSession(params);
        try (PackageInstaller.Session s = pi.openSession(id)) {
            try (InputStream in = new FileInputStream(apk); OutputStream out = s.openWrite("bravo-car.apk", 0, apk.length())) {
                byte[] buf = new byte[16384];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                s.fsync(out);
            }
            int flags = PendingIntent.FLAG_UPDATE_CURRENT
                    | (android.os.Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0);
            PendingIntent volta = PendingIntent.getBroadcast(c, id,
                    new Intent(c, Instalacao.class).setPackage(c.getPackageName()), flags);
            s.commit(volta.getIntentSender());
        }
    }
}
