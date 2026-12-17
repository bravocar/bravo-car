package br.com.bravo.car;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AtualizacaoTest {

    private static final String BASE = "https://exemplo.com/bravo-car/versao.json";

    private static String json(int codigo, String apk) {
        return "{\"app\":\"Bravo Car\",\"versionCode\":" + codigo + ",\"versionName\":\"1.2\","
                + "\"apk\":\"" + apk + "\",\"sha256\":\"ABCDEF\",\"notas\":\"Melhorias no clima\"}";
    }

    @Test public void leAVersao() {
        Atualizacao.Versao v = Atualizacao.ler(json(3, "BravoCar-1.2.apk"), BASE);
        assertEquals(3, v.codigo);
        assertEquals("1.2", v.nome);
        assertEquals("abcdef", v.sha256);
        assertEquals("Melhorias no clima", v.notas);
    }

    @Test public void apkComCaminhoRelativoFicaNaMesmaPasta() {
        Atualizacao.Versao v = Atualizacao.ler(json(3, "BravoCar-1.2.apk"), BASE);
        assertEquals("https://exemplo.com/bravo-car/BravoCar-1.2.apk", v.urlApk);
    }

    @Test public void apkComEnderecoCompletoFicaComoEsta() {
        Atualizacao.Versao v = Atualizacao.ler(json(3, "https://outro.com/a.apk"), BASE);
        assertEquals("https://outro.com/a.apk", v.urlApk);
    }

    @Test public void soAvisaSeForMaisNova() {
        Atualizacao.Versao v = Atualizacao.ler(json(3, "a.apk"), BASE);
        assertTrue(v.maisNovaQue(2));
        assertFalse(v.maisNovaQue(3));
        assertFalse(v.maisNovaQue(4));
    }

    @Test public void recusaArquivoDeOutroApp() {
        assertNull(Atualizacao.ler("{\"app\":\"Outro\",\"versionCode\":9,\"apk\":\"a.apk\",\"sha256\":\"ab\"}", BASE));
    }

    @Test public void recusaSemConferenciaDoArquivo() {
        // sem sha256 não dá para garantir que o APK baixado é o certo
        assertNull(Atualizacao.ler("{\"app\":\"Bravo Car\",\"versionCode\":9,\"apk\":\"a.apk\"}", BASE));
    }

    @Test public void recusaTextoQueNaoEJson() {
        assertNull(Atualizacao.ler("<html>erro</html>", BASE));
    }

    @Test public void apkPorHttpSoSeOAvisoTambemForHttp() {
        // aviso em https não pode mandar baixar o APK por http (sem criptografia)
        assertNull(Atualizacao.ler(json(3, "http://exemplo.com/a.apk"), BASE));
    }

    @Test public void hashDoArquivo() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                Atualizacao.sha256(new java.io.ByteArrayInputStream("abc".getBytes())));
    }
}
