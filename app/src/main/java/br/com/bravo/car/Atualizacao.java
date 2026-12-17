package br.com.bravo.car;

import org.json.JSONObject;

import java.io.InputStream;
import java.net.URI;
import java.security.MessageDigest;

/**
 * Lê o aviso de versão nova (versao.json) publicado junto com o APK. Lógica pura, testada no PC.
 * Formato do arquivo: docs/atualizacoes.md
 */
final class Atualizacao {
    private Atualizacao() { }

    static final class Versao {
        int codigo;
        String nome, urlApk, sha256, notas;

        boolean maisNovaQue(int codigoInstalado) { return codigo > codigoInstalado; }
    }

    /** Devolve null se o arquivo não for um aviso válido do Bravo Car. */
    static Versao ler(String json, String urlDoAviso) {
        try {
            JSONObject o = new JSONObject(json);
            if (!Backup.APP.equals(o.optString("app"))) return null;
            Versao v = new Versao();
            v.codigo = o.getInt("versionCode");
            v.nome = o.optString("versionName", String.valueOf(v.codigo));
            v.sha256 = o.optString("sha256", "").trim().toLowerCase(java.util.Locale.ROOT);
            v.notas = o.optString("notas", "");
            if (v.sha256.isEmpty()) return null;
            URI apk = new URI(urlDoAviso).resolve(o.getString("apk"));
            boolean avisoSeguro = urlDoAviso.startsWith("https://");
            if (avisoSeguro && !"https".equals(apk.getScheme())) return null;
            v.urlApk = apk.toString();
            return v;
        } catch (Exception e) {
            return null;
        }
    }

    /** SHA-256 em hexadecimal minúsculo. */
    static String sha256(InputStream in) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[16384];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
            StringBuilder sb = new StringBuilder();
            for (byte b : md.digest()) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
}
