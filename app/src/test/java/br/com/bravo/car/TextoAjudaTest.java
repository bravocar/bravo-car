package br.com.bravo.car;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

public class TextoAjudaTest {

    private static List<TextoAjuda.Bloco> ler(String... linhas) {
        return TextoAjuda.ler(String.join("\n", linhas));
    }

    @Test public void tituloComNivelEAncora() {
        List<TextoAjuda.Bloco> b = ler("## Não deixar o Android fechar a música");
        assertEquals(1, b.size());
        assertEquals(TextoAjuda.Tipo.TITULO, b.get(0).tipo);
        assertEquals(2, b.get(0).nivel);
        assertEquals("Não deixar o Android fechar a música", b.get(0).texto);
        assertEquals("não-deixar-o-android-fechar-a-música", b.get(0).ancora);
    }

    @Test public void ancoraComoNoGitHub() {
        // símbolos somem, cada espaço vira hífen (como o GitHub gera os links de seção)
        assertEquals("a-engrenagem--menu-de-opções", TextoAjuda.ancora("A engrenagem ⚙ (menu de opções)"));
        assertEquals("tela-carro", TextoAjuda.ancora("Tela \"Carro\""));
    }

    @Test public void linhasSeguidasFormamUmParagrafoComQuebra() {
        List<TextoAjuda.Bloco> b = ler("**Pergunta?**", "Resposta.", "", "Outro.");
        assertEquals(2, b.size());
        assertEquals(TextoAjuda.Tipo.PARAGRAFO, b.get(0).tipo);
        assertEquals("**Pergunta?**\nResposta.", b.get(0).texto);
        assertEquals("Outro.", b.get(1).texto);
    }

    @Test public void listasSimplesENumeradas() {
        List<TextoAjuda.Bloco> b = ler("- um", "   - dentro", "2. dois");
        assertEquals(TextoAjuda.Tipo.ITEM, b.get(0).tipo);
        assertEquals("um", b.get(0).texto);
        assertEquals(TextoAjuda.Tipo.ITEM, b.get(1).tipo);
        assertEquals(1, b.get(1).nivel);
        assertEquals(TextoAjuda.Tipo.NUMERADO, b.get(2).tipo);
        assertEquals("2. dois", b.get(2).texto);
    }

    @Test public void tabelaSemALinhaDeTracos() {
        List<TextoAjuda.Bloco> b = ler("| App | Por quê |", "|---|---|", "| Waze | Navegação |");
        assertEquals(2, b.size());
        assertEquals(TextoAjuda.Tipo.CABECALHO_TABELA, b.get(0).tipo);
        assertArrayEquals(new String[]{"App", "Por quê"}, b.get(0).celulas);
        assertEquals(TextoAjuda.Tipo.LINHA_TABELA, b.get(1).tipo);
        assertArrayEquals(new String[]{"Waze", "Navegação"}, b.get(1).celulas);
    }

    @Test public void blocoDeCodigoFicaComoEsta() {
        List<TextoAjuda.Bloco> b = ler("   ```powershell", "   adb tcpip 5555", "   ```", "depois");
        assertEquals(TextoAjuda.Tipo.CODIGO, b.get(0).tipo);
        assertEquals("adb tcpip 5555", b.get(0).texto);
        assertEquals("depois", b.get(1).texto);
    }

    @Test public void separador() {
        assertEquals(TextoAjuda.Tipo.SEPARADOR, ler("---").get(0).tipo);
    }

    @Test public void trechosComNegritoCodigoELink() {
        List<TextoAjuda.Trecho> t = TextoAjuda.trechos("Toque **Início** e veja `x` no [Guia](guia-de-uso.md).");
        assertEquals("Toque ", t.get(0).texto);
        assertFalse(t.get(0).negrito);
        assertEquals("Início", t.get(1).texto);
        assertTrue(t.get(1).negrito);
        assertEquals("x", t.get(3).texto);
        assertTrue(t.get(3).codigo);
        assertEquals("Guia", t.get(5).texto);
        assertEquals("guia-de-uso.md", t.get(5).link);
        assertEquals(".", t.get(6).texto);
    }

    @Test public void asteriscoSozinhoNaoViraNegrito() {
        List<TextoAjuda.Trecho> t = TextoAjuda.trechos("2 * 3");
        assertEquals(1, t.size());
        assertEquals("2 * 3", t.get(0).texto);
    }

    /** Os documentos de verdade: todo link interno precisa levar a um documento e seção que existem. */
    @Test public void linksDosDocumentosDoAppFuncionam() throws Exception {
        java.util.Map<String, java.util.Set<String>> ancoras = new java.util.HashMap<>();
        java.util.Map<String, List<TextoAjuda.Bloco>> docs = new java.util.HashMap<>();
        for (String d : TextoAjuda.DOCUMENTOS) {
            java.nio.file.Path p = java.nio.file.Paths.get("..", "docs", d);
            List<TextoAjuda.Bloco> blocos = TextoAjuda.ler(new String(java.nio.file.Files.readAllBytes(p), "UTF-8"));
            docs.put(d, blocos);
            java.util.Set<String> a = new java.util.HashSet<>();
            for (TextoAjuda.Bloco b : blocos) if (b.ancora != null) a.add(b.ancora);
            ancoras.put(d, a);
        }
        int conferidos = 0;
        for (String d : TextoAjuda.DOCUMENTOS) {
            for (TextoAjuda.Bloco b : docs.get(d)) {
                List<String> textos = new java.util.ArrayList<>();
                if (b.texto != null) textos.add(b.texto);
                if (b.celulas != null) textos.addAll(java.util.Arrays.asList(b.celulas));
                for (String txt : textos) for (TextoAjuda.Trecho t : TextoAjuda.trechos(txt)) {
                    if (t.link == null) continue;
                    String[] dest = TextoAjuda.destino(t.link, d);
                    if (dest == null) continue;
                    conferidos++;
                    assertTrue(d + " → " + t.link, dest[1].isEmpty() || ancoras.get(dest[0]).contains(dest[1]));
                }
            }
        }
        assertTrue("devia haver links internos", conferidos > 3);
    }

    @Test public void destinoDosLinks() {
        assertArrayEquals(new String[]{"guia-de-uso.md", "atualizações"},
                TextoAjuda.destino("guia-de-uso.md#atualizações", "perguntas-frequentes.md"));
        assertArrayEquals(new String[]{"perguntas-frequentes.md", "problemas-comuns"},
                TextoAjuda.destino("#problemas-comuns", "perguntas-frequentes.md"));
        assertArrayEquals(new String[]{"politica-de-privacidade.md", ""},
                TextoAjuda.destino("politica-de-privacidade.md", "guia-de-uso.md"));
        // fora do app: sites e documentos que não vêm com o app
        assertNull(TextoAjuda.destino("https://github.com/bravocar/bravo-car/issues", "guia-de-uso.md"));
        assertNull(TextoAjuda.destino("para-programadores.md", "guia-de-uso.md"));
        assertNull(TextoAjuda.destino("../LICENSE", "guia-de-uso.md"));
    }
}
