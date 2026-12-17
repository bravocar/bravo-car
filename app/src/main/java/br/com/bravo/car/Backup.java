package br.com.bravo.car;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Arquivo de configurações (.json) para salvar, enviar (WhatsApp, Drive, Dropbox…) e importar.
 * Só leva as escolhas do usuário: nada de clima guardado nem posição do celular.
 */
final class Backup {
    private Backup() { }

    static final String APP = "Bravo Car";
    static final String NOME_ARQUIVO = "bravo-car-config.json";

    private static final String[] TEXTOS = {"luz", "cidade", "q0", "q1", "q2", "q3", "q4", "q5"};
    private static final String[] INTEIROS = {"letraPct", "apagarMin", "cor"};
    private static final String[] SIMNAO = {"fahr", "seis", "velocidade", "abrirNav", "direita"};
    private static final String[] DECIMAIS = {"cidadeLat", "cidadeLon"};

    static String exportar(Map<String, ?> prefs) throws JSONException {
        JSONObject c = new JSONObject();
        for (String k : TEXTOS) if (prefs.get(k) instanceof String) c.put(k, prefs.get(k));
        if (!c.has("cidade")) c.put("cidade", ""); // "" = clima automático (desfaz cidade fixa ao importar)
        for (String k : INTEIROS) if (prefs.get(k) instanceof Integer) c.put(k, prefs.get(k));
        for (String k : SIMNAO) if (prefs.get(k) instanceof Boolean) c.put(k, prefs.get(k));
        for (String k : DECIMAIS) if (prefs.get(k) instanceof Float) c.put(k, ((Float) prefs.get(k)).doubleValue());
        return new JSONObject().put("app", APP).put("versao", 1).put("config", c).toString(2);
    }

    /** Lê o arquivo; devolve só as chaves conhecidas, com o tipo certo. */
    static Map<String, Object> importar(String json) throws JSONException {
        JSONObject o = new JSONObject(json);
        if (!APP.equals(o.optString("app"))) throw new JSONException("não é um arquivo do Bravo Car");
        JSONObject c = o.getJSONObject("config");
        Map<String, Object> m = new HashMap<>();
        Iterator<String> it = c.keys();
        while (it.hasNext()) {
            String k = it.next();
            Object v = c.get(k);
            if (tem(TEXTOS, k) && v instanceof String) m.put(k, v);
            else if (tem(INTEIROS, k) && v instanceof Number) m.put(k, ((Number) v).intValue());
            else if (tem(SIMNAO, k) && v instanceof Boolean) m.put(k, v);
            else if (tem(DECIMAIS, k) && v instanceof Number) m.put(k, ((Number) v).floatValue());
        }
        return m;
    }

    private static boolean tem(String[] l, String k) {
        for (String s : l) if (s.equals(k)) return true;
        return false;
    }
}
