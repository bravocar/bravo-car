package br.com.bravo.car;

/**
 * Cores do painel no modo claro (dia) e escuro (noite). Os layouts e o código usam as cores do
 * modo escuro; no claro, os cinzas viram os equivalentes escuros sobre fundo claro.
 * A cor de destaque escolhida pelo usuário nunca muda. Lógica pura, sem Android.
 */
final class Tema {
    static final int LARANJA = 0xFFFF8C1A;
    static final int VERMELHO = 0xFFFF3B30;
    static final int VERDE = 0xFF34C759;

    final boolean claro;

    Tema(boolean claro) { this.claro = claro; }

    /** Dia fixo = claro; noite fixa = escuro; automático segue o sol. */
    static boolean claro(String luz, boolean ehNoite) {
        if (Config.LUZ_DIA.equals(luz)) return true;
        if (Config.LUZ_NOITE.equals(luz)) return false;
        return !ehNoite;
    }

    int fundo() { return claro ? 0xFFECECEC : 0xFF000000; }

    /** Fundo dos quadros cheios. */
    int quadro(boolean noite) { return claro ? 0xFFFFFFFF : noite ? 0xFF141414 : 0xFF262626; }

    /** Borda pontilhada dos quadros vazios. */
    int bordaVazia() { return claro ? 0xFF9A9A9A : 0xFF666666; }

    /** Ícone de "Apps" (grade de quadradinhos). */
    int iconeApps() { return claro ? 0xFF444444 : 0xFFDDDDDD; }

    /**
     * Cor de texto: cinzas (branco, cinza claro…) viram o equivalente para fundo claro;
     * cores (destaque, verde, vermelho) ficam como estão.
     */
    int texto(int corEscura) {
        if (!claro || !cinza(corEscura)) return corEscura;
        int v = corEscura & 0xFF;          // 0xFF = branco … 0x55 = apagado
        int novo = 0x11 + (0xFF - v) * (0x99 - 0x11) / (0xFF - 0x55);
        if (v <= 0x55) novo = 0xA0;        // "apagado" (sem chip, desligado): cinza claro discreto
        return 0xFF000000 | (novo << 16) | (novo << 8) | novo;
    }

    /** Cores dos indicadores (GPS, sinal, Wi-Fi): no claro, versões mais escuras para dar contraste. */
    int status(int cor) {
        if (!claro) return cor;
        if (cor == VERDE) return 0xFF1E8E3E;
        if (cor == LARANJA) return 0xFFD06A00;
        if (cor == VERMELHO) return 0xFFD32F2F;
        return texto(cor);
    }

    private static boolean cinza(int c) {
        int r = (c >> 16) & 0xFF, g = (c >> 8) & 0xFF, b = c & 0xFF;
        return r == g && g == b && (c >>> 24) == 0xFF;
    }
}
