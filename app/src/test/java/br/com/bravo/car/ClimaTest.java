package br.com.bravo.car;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

public class ClimaTest {

    /** Resposta do Open-Meteo resumida: 2 dias, 48 horas. */
    private static String previsao(int codigoAtual, int ehDia) {
        StringBuilder horas = new StringBuilder(), temps = new StringBuilder(), cods = new StringBuilder();
        for (int i = 0; i < 48; i++) {
            if (i > 0) { horas.append(','); temps.append(','); cods.append(','); }
            horas.append(String.format("\"2026-12-%02dT%02d:00\"", 16 + i / 24, i % 24));
            temps.append(20 + i % 24 / 2.0);
            cods.append(i % 24 < 12 ? 0 : 61);
        }
        return "{\"current\":{\"time\":\"2026-12-16T15:00\",\"temperature_2m\":27.6,"
                + "\"weather_code\":" + codigoAtual + ",\"is_day\":" + ehDia + "},"
                + "\"hourly\":{\"time\":[" + horas + "],\"temperature_2m\":[" + temps + "],"
                + "\"weather_code\":[" + cods + "]}}";
    }

    @Test public void leAgora() throws Exception {
        Clima.Previsao p = Clima.ler(previsao(3, 1), 15);
        assertEquals(27.6, p.temperatura, 0.01);
        assertEquals(3, p.codigo);
        assertTrue(p.dia);
    }

    @Test public void horariosACada2hAteAsNoite() throws Exception {
        List<Clima.Hora> h = Clima.ler(previsao(0, 1), 15).proximas;
        // 17h, 19h, 21h, 23h
        assertEquals(4, h.size());
        assertEquals(17, h.get(0).hora);
        assertEquals(23, h.get(3).hora);
        assertEquals(20 + 17 / 2.0, h.get(0).temperatura, 0.01);
        assertEquals(61, h.get(0).codigo);
    }

    @Test public void deNoiteMostraPeloMenos3PassandoParaAmanha() throws Exception {
        List<Clima.Hora> h = Clima.ler(previsao(0, 0), 22).proximas;
        assertEquals(3, h.size());
        assertEquals(0, h.get(0).hora);
        assertEquals(4, h.get(2).hora);
    }

    @Test public void grausCelsiusEFahrenheit() {
        assertEquals("28°", Clima.grau(27.6, false));
        assertEquals("82°", Clima.grau(27.6, true));
        assertEquals("-3°", Clima.grau(-2.6, false));
    }

    @Test public void icones() {
        assertEquals("☀", Clima.icone(0, true));
        assertEquals("🌙", Clima.icone(0, false));
        assertEquals("☁", Clima.icone(3, true));
        assertEquals("🌧", Clima.icone(61, true));
        assertEquals("⛈", Clima.icone(95, true));
    }

    @Test public void leCidades() throws Exception {
        String json = "{\"results\":[{\"name\":\"Ribeirão Preto\",\"latitude\":-21.17,"
                + "\"longitude\":-47.81,\"admin1\":\"São Paulo\",\"country\":\"Brasil\"},"
                + "{\"name\":\"Preto\",\"latitude\":1,\"longitude\":2,\"country\":\"X\"}]}";
        List<Clima.Cidade> c = Clima.lerCidades(json);
        assertEquals(2, c.size());
        assertEquals("Ribeirão Preto, São Paulo", c.get(0).nome);
        assertEquals(-21.17, c.get(0).lat, 0.001);
        assertEquals("Preto, X", c.get(1).nome);
    }

    @Test public void semResultadoListaVazia() throws Exception {
        assertEquals(0, Clima.lerCidades("{}").size());
    }
}
