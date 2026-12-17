package br.com.bravo.car;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Lê os documentos de docs/ (Markdown simples) para a tela de Ajuda: títulos, parágrafos, listas,
 * tabelas, código, negrito e links. Lógica pura, sem Android, para dar para testar.
 */
final class TextoAjuda {
    private TextoAjuda() { }

    /** Documentos que vão dentro do app, na ordem das abas da Ajuda. */
    static final String[] DOCUMENTOS = {
            "guia-de-uso.md", "perguntas-frequentes.md", "instalar-e-testar.md", "politica-de-privacidade.md"};
    static final String[] NOMES = {"Como usar", "Perguntas e dicas", "Instalação", "Privacidade"};

    enum Tipo { TITULO, PARAGRAFO, ITEM, NUMERADO, CABECALHO_TABELA, LINHA_TABELA, CODIGO, SEPARADOR }

    static final class Bloco {
        final Tipo tipo;
        final int nivel;        // título: 1 a 6; item: 0 ou 1 (dentro de outro)
        final String texto;
        final String ancora;    // só títulos
        final String[] celulas; // só tabelas

        Bloco(Tipo tipo, int nivel, String texto, String ancora, String[] celulas) {
            this.tipo = tipo; this.nivel = nivel; this.texto = texto; this.ancora = ancora; this.celulas = celulas;
        }
    }

    static final class Trecho {
        final String texto;
        final boolean negrito;
        final boolean codigo;
        final String link; // null = sem link

        Trecho(String texto, boolean negrito, boolean codigo, String link) {
            this.texto = texto; this.negrito = negrito; this.codigo = codigo; this.link = link;
        }
    }

    static List<Bloco> ler(String md) {
        List<Bloco> blocos = new ArrayList<>();
        StringBuilder paragrafo = new StringBuilder();
        StringBuilder codigo = null;
        boolean naTabela = false;

        for (String bruta : md.replace("\r", "").split("\n", -1)) {
            String l = bruta.trim();

            if (codigo != null) {                       // dentro de ``` … ```
                if (l.startsWith("```")) {
                    blocos.add(new Bloco(Tipo.CODIGO, 0, codigo.toString(), null, null));
                    codigo = null;
                } else {
                    if (codigo.length() > 0) codigo.append('\n');
                    codigo.append(l);
                }
                continue;
            }
            if (l.startsWith("```")) { fechar(paragrafo, blocos); codigo = new StringBuilder(); naTabela = false; continue; }

            if (l.isEmpty()) { fechar(paragrafo, blocos); naTabela = false; continue; }

            if (l.startsWith("|")) {
                fechar(paragrafo, blocos);
                String[] celulas = celulas(l);
                if (eLinhaDeTracos(celulas)) continue;
                blocos.add(new Bloco(naTabela ? Tipo.LINHA_TABELA : Tipo.CABECALHO_TABELA, 0, null, null, celulas));
                naTabela = true;
                continue;
            }
            naTabela = false;

            if (l.startsWith("#")) {
                fechar(paragrafo, blocos);
                int n = 0;
                while (n < l.length() && l.charAt(n) == '#') n++;
                String t = l.substring(n).trim();
                blocos.add(new Bloco(Tipo.TITULO, n, t, ancora(t), null));
            } else if (l.equals("---")) {
                fechar(paragrafo, blocos);
                blocos.add(new Bloco(Tipo.SEPARADOR, 0, "", null, null));
            } else if (l.startsWith("- ") || l.startsWith("* ")) {
                fechar(paragrafo, blocos);
                int recuo = bruta.length() - bruta.replaceAll("^\\s+", "").length();
                blocos.add(new Bloco(Tipo.ITEM, recuo >= 2 ? 1 : 0, l.substring(2).trim(), null, null));
            } else if (l.matches("\\d+\\. .*")) {
                fechar(paragrafo, blocos);
                blocos.add(new Bloco(Tipo.NUMERADO, Integer.parseInt(l.substring(0, l.indexOf('.'))), l, null, null));
            } else {
                if (paragrafo.length() > 0) paragrafo.append('\n');
                paragrafo.append(l);
            }
        }
        fechar(paragrafo, blocos);
        if (codigo != null) blocos.add(new Bloco(Tipo.CODIGO, 0, codigo.toString(), null, null));
        return blocos;
    }

    private static void fechar(StringBuilder p, List<Bloco> blocos) {
        if (p.length() == 0) return;
        blocos.add(new Bloco(Tipo.PARAGRAFO, 0, p.toString(), null, null));
        p.setLength(0);
    }

    private static String[] celulas(String linha) {
        String l = linha.trim();
        if (l.startsWith("|")) l = l.substring(1);
        if (l.endsWith("|")) l = l.substring(0, l.length() - 1);
        String[] c = l.split("\\|", -1);
        for (int i = 0; i < c.length; i++) c[i] = c[i].trim();
        return c;
    }

    private static boolean eLinhaDeTracos(String[] celulas) {
        for (String c : celulas) if (!c.matches(":?-+:?")) return false;
        return true;
    }

    /** Âncora de um título, como o GitHub gera: minúsculas, sem símbolos, espaço vira hífen. */
    static String ancora(String titulo) {
        StringBuilder s = new StringBuilder();
        for (char c : titulo.toLowerCase(new Locale("pt", "BR")).toCharArray()) {
            if (Character.isLetterOrDigit(c) || c == '-' || c == '_') s.append(c);
            else if (c == ' ') s.append('-');
        }
        return s.toString();
    }

    /** Divide uma linha em trechos: **negrito**, `código` e [texto](link). */
    static List<Trecho> trechos(String linha) {
        List<Trecho> t = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean negrito = false;
        int i = 0;
        while (i < linha.length()) {
            char c = linha.charAt(i);
            if (c == '*' && linha.startsWith("**", i) && (negrito || linha.indexOf("**", i + 2) > 0)) {
                juntar(t, atual, negrito, false, null);
                negrito = !negrito;
                i += 2;
            } else if (c == '`' && linha.indexOf('`', i + 1) > 0) {
                juntar(t, atual, negrito, false, null);
                int fim = linha.indexOf('`', i + 1);
                t.add(new Trecho(linha.substring(i + 1, fim), negrito, true, null));
                i = fim + 1;
            } else if (c == '[' && link(linha, i) != null) {
                int[] p = link(linha, i);
                juntar(t, atual, negrito, false, null);
                String texto = linha.substring(i + 1, p[0]).replace("**", "");
                t.add(new Trecho(texto, negrito, false, linha.substring(p[0] + 2, p[1])));
                i = p[1] + 1;
            } else {
                atual.append(c);
                i++;
            }
        }
        juntar(t, atual, negrito, false, null);
        return t;
    }

    /** Posições do "]" e do ")" de um link que começa em i, ou null se não for link. */
    private static int[] link(String s, int i) {
        int fecha = s.indexOf("](", i);
        if (fecha < 0 || s.indexOf('\n', i) >= 0 && s.indexOf('\n', i) < fecha) return null;
        int fim = s.indexOf(')', fecha);
        return fim < 0 ? null : new int[]{fecha, fim};
    }

    private static void juntar(List<Trecho> t, StringBuilder sb, boolean negrito, boolean codigo, String link) {
        if (sb.length() == 0) return;
        t.add(new Trecho(sb.toString(), negrito, codigo, link));
        sb.setLength(0);
    }

    /**
     * Para onde um link leva dentro da Ajuda: {documento, âncora} ("" = início do documento),
     * ou null se for um site ou um documento que não vem com o app.
     */
    static String[] destino(String url, String docAtual) {
        if (url.startsWith("#")) return new String[]{docAtual, url.substring(1)};
        int h = url.indexOf('#');
        String doc = h < 0 ? url : url.substring(0, h);
        String anc = h < 0 ? "" : url.substring(h + 1);
        return Arrays.asList(DOCUMENTOS).contains(doc) ? new String[]{doc, anc} : null;
    }
}
