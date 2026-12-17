package br.com.bravo.car;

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
        assertNull(Categorias.deQualCategoria("com.whatsapp"));
    }
}
