package br.com.bravo.car;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONException;
import org.junit.Test;

public class BackupTest {

    private static Map<String, Object> exemplo() {
        Map<String, Object> m = new HashMap<>();
        m.put("luz", "noite");
        m.put("fahr", true);
        m.put("letraPct", 70);
        m.put("cidade", "Ribeirão Preto, São Paulo");
        m.put("cidadeLat", -21.17f);
        m.put("q0", "com.waze");
        m.put("climaJson", "{muito grande}"); // não vai no arquivo
        m.put("lat", -20.9f);                  // posição: não vai no arquivo
        return m;
    }

    @Test public void idaEVoltaMantemOsTipos() throws JSONException {
        Map<String, Object> volta = Backup.importar(Backup.exportar(exemplo()));
        assertEquals("noite", volta.get("luz"));
        assertEquals(Boolean.TRUE, volta.get("fahr"));
        assertEquals(70, volta.get("letraPct"));
        assertEquals("Ribeirão Preto, São Paulo", volta.get("cidade"));
        assertEquals(-21.17f, (Float) volta.get("cidadeLat"), 0.001f);
        assertEquals("com.waze", volta.get("q0"));
    }

    @Test public void naoLevaClimaNemPosicao() throws JSONException {
        String json = Backup.exportar(exemplo());
        assertFalse(json.contains("climaJson"));
        assertFalse(json.contains("\"lat\""));
        assertTrue(json.contains("Bravo Car"));
    }

    @Test(expected = JSONException.class)
    public void recusaArquivoDeOutroApp() throws JSONException {
        Backup.importar("{\"app\":\"Outro\",\"config\":{}}");
    }

    @Test public void ignoraChavesDesconhecidasETiposErrados() throws JSONException {
        Map<String, Object> v = Backup.importar("{\"app\":\"Bravo Car\",\"versao\":1,"
                + "\"config\":{\"luz\":\"dia\",\"hackear\":1,\"letraPct\":\"grande\"}}");
        assertEquals("dia", v.get("luz"));
        assertFalse(v.containsKey("hackear"));
        assertFalse(v.containsKey("letraPct"));
    }
}
