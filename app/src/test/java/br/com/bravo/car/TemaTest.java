package br.com.bravo.car;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TemaTest {

    @Test public void diaEClaroNoiteEEscura() {
        assertTrue(Tema.claro(Config.LUZ_DIA, false));
        assertFalse(Tema.claro(Config.LUZ_NOITE, false));
        // automático: segue o sol
        assertTrue(Tema.claro(Config.LUZ_AUTO, false));
        assertFalse(Tema.claro(Config.LUZ_AUTO, true));
        // dia e noite fixos ignoram o sol
        assertTrue(Tema.claro(Config.LUZ_DIA, true));
        assertFalse(Tema.claro(Config.LUZ_NOITE, false));
    }

    @Test public void escuroNaoMudaNenhumaCor() {
        Tema t = new Tema(false);
        assertEquals(0xFFFFFFFF, t.texto(0xFFFFFFFF));
        assertEquals(0xFFAAAAAA, t.texto(0xFFAAAAAA));
        assertEquals(0xFF000000, t.fundo());
    }

    @Test public void claroTrocaCinzasPorEscurosEFundoClaro() {
        Tema t = new Tema(true);
        // texto branco vira quase preto; cinza claro vira cinza escuro (legível no fundo claro)
        assertEquals(0xFF111111, t.texto(0xFFFFFFFF));
        assertTrue(brilho(t.texto(0xFFAAAAAA)) < 0x70);
        assertTrue(brilho(t.texto(0xFFCCCCCC)) < brilho(t.texto(0xFFAAAAAA)));
        assertTrue(brilho(t.fundo()) > 0xE0);
        assertEquals(0xFFFFFFFF, t.quadro(false));
    }

    @Test public void claroNaoMexeNaCorDeDestaqueEscolhida() {
        Tema t = new Tema(true);
        for (int cor : Config.CORES) assertEquals(cor, t.texto(cor));
    }

    @Test public void claroEscureceOsVerdesELaranjasDosIndicadores() {
        Tema t = new Tema(true);
        assertNotEquals(Tema.VERDE, t.status(Tema.VERDE));
        assertTrue(brilho(t.status(Tema.VERDE)) < brilho(Tema.VERDE));
        assertEquals(Tema.VERDE, new Tema(false).status(Tema.VERDE));
    }

    private static int brilho(int cor) {
        return (((cor >> 16) & 0xFF) + ((cor >> 8) & 0xFF) + (cor & 0xFF)) / 3;
    }
}
