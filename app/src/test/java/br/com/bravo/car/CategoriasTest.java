package br.com.bravo.car;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

public class CategoriasTest {

    private static Set<String> instalados(String... p) { return new HashSet<>(Arrays.asList(p)); }

    @Test public void sugereOWazeQuandoInstalado() {
        assertEquals("com.waze", Categorias.sugerir(Categorias.NAVEGACAO,
                instalados("com.waze", "com.spotify.music")));
    }

    @Test public void semNenhumAppConhecidoNaoSugere() {
        assertNull(Categorias.sugerir(Categorias.MUSICA, Collections.<String>emptySet()));
    }

    @Test public void respeitaAOrdemDePreferencia() {
        // Spotify vem antes do YouTube Music na lista
        assertEquals("com.spotify.music", Categorias.sugerir(Categorias.MUSICA,
                instalados("com.google.android.apps.youtube.music", "com.spotify.music")));
    }

    @Test public void assistenteGemini() {
        assertEquals("com.google.android.apps.bard", Categorias.sugerir(Categorias.ASSISTENTE,
                instalados("com.google.android.apps.bard", "com.openai.chatgpt")));
    }

    @Test public void categoriaLivreNaoSugere() {
        assertNull(Categorias.sugerir(Categorias.LIVRE, instalados("com.waze")));
    }

    @Test public void reconheceACategoriaDeUmApp() {
        assertEquals(Categorias.MUSICA, Categorias.deQualCategoria("com.spotify.music"));
        assertEquals(Categorias.MENSAGEIRO, Categorias.deQualCategoria("com.whatsapp"));
        assertNull(Categorias.deQualCategoria("com.instagram.android"));
    }

    @Test public void mensageiroSugereWhatsAppAntesDoTelegram() {
        assertEquals("com.whatsapp", Categorias.sugerir(Categorias.MENSAGEIRO,
                instalados("org.telegram.messenger", "com.whatsapp")));
        assertEquals("Mensageiro", Categorias.titulo(Categorias.MENSAGEIRO));
    }

    // posições salvas: 0 navegação, 1 música, 2 assistente, 3 apps, 4 mensageiro, 5 livre
    @Test public void seisQuadrosDeixaAssistenteEAppsEmbaixo() {
        assertArrayEquals(new int[]{0, 1, 4, 5, 2, 3}, Categorias.ordemNaTela(true));
        assertEquals(Categorias.MENSAGEIRO, Config.CATEGORIAS[4]);
        assertEquals(Categorias.LIVRE, Config.CATEGORIAS[5]);
    }

    @Test public void quatroQuadrosMantemNavegacaoMusicaAssistenteApps() {
        assertArrayEquals(new int[]{0, 1, 2, 3}, Categorias.ordemNaTela(false));
    }
}
