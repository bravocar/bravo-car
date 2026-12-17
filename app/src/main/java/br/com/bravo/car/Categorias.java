package br.com.bravo.car;

import java.util.Set;

/** Categorias dos quadros e os apps conhecidos de cada uma, em ordem de preferência. */
final class Categorias {
    private Categorias() { }

    static final String NAVEGACAO = "navegacao";
    static final String MUSICA = "musica";
    static final String ASSISTENTE = "assistente";
    static final String MENSAGEIRO = "mensageiro";
    static final String APPS = "apps";
    static final String LIVRE = "livre";

    /**
     * Em que ordem as posições salvas (q0…q5, ver Config.CATEGORIAS) aparecem na grade, de 2 em 2.
     * Com 6 quadros, Assistente e Apps vão para a última fila; com 4, ficam embaixo também.
     */
    static int[] ordemNaTela(boolean seisQuadros) {
        return seisQuadros ? new int[]{0, 1, 4, 5, 2, 3} : new int[]{0, 1, 2, 3};
    }

    static final String[] PACOTES_NAVEGACAO = {
            "com.waze",
            "com.google.android.apps.maps",
            "net.osmand", "net.osmand.plus",
            "com.here.app.maps",
            "com.sygic.aura",
            "cz.seznam.mapy",
    };

    static final String[] PACOTES_MUSICA = {
            "com.spotify.music",
            "com.google.android.apps.youtube.music",
            "deezer.android.app",
            "com.amazon.mp3",
            "com.apple.android.music",
            "com.soundcloud.android",
            "com.audible.application",
            "com.globo.globoplay",
    };

    static final String[] PACOTES_ASSISTENTE = {
            "com.google.android.apps.bard",
            "com.openai.chatgpt",
            "com.anthropic.claude",
            "com.microsoft.copilot",
            "ai.perplexity.app.android",
            "com.google.android.googlequicksearchbox",
    };

    static final String[] PACOTES_MENSAGEIRO = {
            "com.whatsapp",
            "com.whatsapp.w4b",
            "org.telegram.messenger",
            "org.thoughtcrime.securesms",
            "com.facebook.orca",
            "com.google.android.apps.messaging",
    };

    /** Pacotes conhecidos da categoria (vazio para Apps e Livre). */
    static String[] pacotes(String categoria) {
        if (NAVEGACAO.equals(categoria)) return PACOTES_NAVEGACAO;
        if (MUSICA.equals(categoria)) return PACOTES_MUSICA;
        if (ASSISTENTE.equals(categoria)) return PACOTES_ASSISTENTE;
        if (MENSAGEIRO.equals(categoria)) return PACOTES_MENSAGEIRO;
        return new String[0];
    }

    /** O primeiro app conhecido da categoria que está instalado, ou null. */
    static String sugerir(String categoria, Set<String> instalados) {
        for (String p : pacotes(categoria)) if (instalados.contains(p)) return p;
        return null;
    }

    /** Categoria de um app conhecido, ou null se não for de nenhuma. */
    static String deQualCategoria(String pacote) {
        for (String c : new String[]{NAVEGACAO, MUSICA, ASSISTENTE, MENSAGEIRO})
            for (String p : pacotes(c)) if (p.equals(pacote)) return c;
        return null;
    }

    static String titulo(String categoria) {
        switch (categoria) {
            case NAVEGACAO: return "Navegação";
            case MUSICA: return "Música";
            case ASSISTENTE: return "Assistente";
            case MENSAGEIRO: return "Mensageiro";
            case APPS: return "Apps";
            default: return "Livre";
        }
    }
}
