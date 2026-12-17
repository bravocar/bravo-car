package br.com.bravo.car;

import android.content.Context;
import android.content.SharedPreferences;

/** As escolhas do usuário (engrenagem e quadros), guardadas no próprio celular. */
final class Config {
    static final String LUZ_AUTO = "auto", LUZ_DIA = "dia", LUZ_NOITE = "noite";

    /** Cores de destaque: nome e cor. */
    static final String[] CORES_NOMES = {"Laranja", "Azul", "Verde", "Vermelho"};
    static final int[] CORES = {0xFFFF8C1A, 0xFF1E88E5, 0xFF34C759, 0xFFFF3B30};


    static final int[] APAGAR_MIN = {1, 10, 30};

    /**
     * Categoria de cada posição salva (q0…q5). A ordem na tela é outra: Categorias.ordemNaTela.
     * Não reordenar: as posições estão gravadas nos celulares e nos arquivos de configurações.
     */
    static final String[] CATEGORIAS = {
            Categorias.NAVEGACAO, Categorias.MUSICA,
            Categorias.ASSISTENTE, Categorias.APPS,
            Categorias.MENSAGEIRO, Categorias.LIVRE};

    private final SharedPreferences p;

    Config(Context c) { p = c.getSharedPreferences("painel", Context.MODE_PRIVATE); }

    String luz() { return p.getString("luz", LUZ_AUTO); }
    void luz(String v) { p.edit().putString("luz", v).apply(); }

    boolean fahrenheit() { return p.getBoolean("fahr", false); }
    void fahrenheit(boolean v) { p.edit().putBoolean("fahr", v).apply(); }

    /** Tamanho das letras em %, de 60 a 140, de 10 em 10. */
    static final int LETRA_MIN = 60, LETRA_MAX = 140, LETRA_PASSO = 10;

    int letraPct() { return p.getInt("letraPct", 100); }
    void letraPct(int v) {
        v = Math.max(LETRA_MIN, Math.min(LETRA_MAX, v));
        p.edit().putInt("letraPct", v).apply();
    }

    boolean seisQuadros() { return p.getBoolean("seis", true); }
    void seisQuadros(boolean v) { p.edit().putBoolean("seis", v).apply(); }

    boolean velocidade() { return p.getBoolean("velocidade", false); }
    void velocidade(boolean v) { p.edit().putBoolean("velocidade", v).apply(); }

    boolean abrirNavegacao() { return p.getBoolean("abrirNav", false); }
    void abrirNavegacao(boolean v) { p.edit().putBoolean("abrirNav", v).apply(); }

    int apagarMin() { return p.getInt("apagarMin", 1); }
    void apagarMin(int v) { p.edit().putInt("apagarMin", v).apply(); }

    boolean appsDireita() { return p.getBoolean("direita", false); }
    void appsDireita(boolean v) { p.edit().putBoolean("direita", v).apply(); }

    int cor() { return p.getInt("cor", 0); }
    void cor(int v) { p.edit().putInt("cor", v).apply(); }
    int corDestaque() { return CORES[Math.max(0, Math.min(cor(), CORES.length - 1))]; }

    // ---- local do clima: vazio = automático (posição do celular)
    String cidade() { return p.getString("cidade", ""); }
    double cidadeLat() { return p.getFloat("cidadeLat", 0); }
    double cidadeLon() { return p.getFloat("cidadeLon", 0); }
    void cidade(String nome, double lat, double lon) {
        p.edit().putString("cidade", nome).putFloat("cidadeLat", (float) lat)
                .putFloat("cidadeLon", (float) lon).apply();
    }
    void cidadeAutomatica() { p.edit().remove("cidade").remove("cidadeLat").remove("cidadeLon").apply(); }

    // ---- última posição conhecida (para clima automático e dia/noite)
    boolean temPosicao() { return p.contains("lat"); }
    double lat() { return p.getFloat("lat", 0); }
    double lon() { return p.getFloat("lon", 0); }
    void posicao(double lat, double lon) {
        p.edit().putFloat("lat", (float) lat).putFloat("lon", (float) lon).apply();
    }

    // ---- clima guardado (para mostrar sem internet)
    String climaJson() { return p.getString("climaJson", null); }
    long climaHora() { return p.getLong("climaHora", 0); }
    String climaLocal() { return p.getString("climaLocal", ""); }
    void clima(String json, long quando, String local) {
        p.edit().putString("climaJson", json).putLong("climaHora", quando)
                .putString("climaLocal", local).apply();
    }

    // ---- arquivo de configurações
    /** Tudo o que está gravado + os valores padrão do que nunca foi mexido. */
    java.util.Map<String, Object> todas() {
        java.util.Map<String, Object> m = new java.util.HashMap<>(p.getAll());
        m.put("luz", luz());
        m.put("fahr", fahrenheit());
        m.put("letraPct", letraPct());
        m.put("seis", seisQuadros());
        m.put("velocidade", velocidade());
        m.put("abrirNav", abrirNavegacao());
        m.put("apagarMin", apagarMin());
        m.put("direita", appsDireita());
        m.put("cor", cor());
        return m;
    }

    /** Grava o que veio do arquivo (só chaves conhecidas, já validadas por Backup). */
    void aplicar(java.util.Map<String, Object> m) {
        SharedPreferences.Editor e = p.edit();
        if (m.containsKey("cidade") && "".equals(m.get("cidade"))) {
            e.remove("cidade").remove("cidadeLat").remove("cidadeLon");
            m.remove("cidade");
        }
        for (java.util.Map.Entry<String, Object> x : m.entrySet()) {
            Object v = x.getValue();
            if (v instanceof String) e.putString(x.getKey(), (String) v);
            else if (v instanceof Integer) e.putInt(x.getKey(), (Integer) v);
            else if (v instanceof Boolean) e.putBoolean(x.getKey(), (Boolean) v);
            else if (v instanceof Float) e.putFloat(x.getKey(), (Float) v);
        }
        e.remove("climaHora"); // força buscar o clima de novo (a cidade pode ter mudado)
        e.apply();
    }

    // ---- quadros: app escolhido, ou removido pelo usuário (fica pontilhado)
    /** null = ainda não decidido (vai sugerir); "" = vazio (pontilhado). */
    String quadro(int i) { return p.getString("q" + i, null); }
    void quadro(int i, String pacote) { p.edit().putString("q" + i, pacote == null ? "" : pacote).apply(); }
}
