package br.com.bravo.car;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Clima pelo Open-Meteo (gratuito, sem chave): monta os endereços e lê as respostas. */
final class Clima {
    private Clima() { }

    static final class Hora {
        final int hora; final double temperatura; final int codigo;
        Hora(int hora, double temperatura, int codigo) {
            this.hora = hora; this.temperatura = temperatura; this.codigo = codigo;
        }
    }

    static final class Previsao {
        double temperatura; int codigo; boolean dia;
        final List<Hora> proximas = new ArrayList<>();
    }

    static final class Cidade {
        final String nome; final double lat, lon;
        Cidade(String nome, double lat, double lon) { this.nome = nome; this.lat = lat; this.lon = lon; }
    }

    static String urlPrevisao(double lat, double lon) {
        return String.format(Locale.US, "https://api.open-meteo.com/v1/forecast?latitude=%.2f&longitude=%.2f"
                + "&current=temperature_2m,weather_code,is_day&hourly=temperature_2m,weather_code"
                + "&timezone=auto&forecast_days=2", lat, lon);
    }

    static String urlCidades(String nome) {
        try {
            return "https://geocoding-api.open-meteo.com/v1/search?count=8&language=pt&name="
                    + java.net.URLEncoder.encode(nome.trim(), "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Lê a previsão. horaAgora = hora local (0-23); a lista horária começa hoje às 00h.
     * Próximas: a cada 2 h depois de agora, até as 23h; no mínimo 3 (entrando no dia seguinte).
     */
    static Previsao ler(String json, int horaAgora) throws JSONException {
        JSONObject o = new JSONObject(json);
        JSONObject c = o.getJSONObject("current");
        Previsao p = new Previsao();
        p.temperatura = c.getDouble("temperature_2m");
        p.codigo = c.getInt("weather_code");
        p.dia = c.optInt("is_day", 1) == 1;

        JSONObject h = o.getJSONObject("hourly");
        JSONArray temps = h.getJSONArray("temperature_2m");
        JSONArray cods = h.getJSONArray("weather_code");
        for (int i = horaAgora + 2; i < temps.length() && p.proximas.size() < 6; i += 2) {
            if (i > 23 && p.proximas.size() >= 3) break;
            p.proximas.add(new Hora(i % 24, temps.getDouble(i), cods.getInt(i)));
        }
        return p;
    }

    static List<Cidade> lerCidades(String json) throws JSONException {
        List<Cidade> l = new ArrayList<>();
        JSONArray r = new JSONObject(json).optJSONArray("results");
        if (r == null) return l;
        for (int i = 0; i < r.length(); i++) {
            JSONObject c = r.getJSONObject(i);
            String regiao = c.optString("admin1", "");
            if (regiao.isEmpty()) regiao = c.optString("country", "");
            String nome = c.getString("name") + (regiao.isEmpty() ? "" : ", " + regiao);
            l.add(new Cidade(nome, c.getDouble("latitude"), c.getDouble("longitude")));
        }
        return l;
    }

    /** Baixa um endereço (chamar fora da linha da tela). */
    static String baixar(String url) throws java.io.IOException {
        java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(15000);
        try (java.io.InputStream in = c.getInputStream()) {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) > 0) out.write(b, 0, n);
            return out.toString("UTF-8");
        } finally {
            c.disconnect();
        }
    }

    static String grau(double celsius, boolean fahrenheit) {
        double v = fahrenheit ? celsius * 9 / 5 + 32 : celsius;
        return Math.round(v) + "°";
    }

    /** Emoji pelo código WMO do Open-Meteo. */
    static String icone(int codigo, boolean dia) {
        if (codigo == 0) return dia ? "☀" : "🌙";
        if (codigo <= 2) return dia ? "🌤" : "☁";
        if (codigo == 3) return "☁";
        if (codigo == 45 || codigo == 48) return "🌫";
        if (codigo >= 95) return "⛈";
        if (codigo >= 71 && codigo <= 77 || codigo == 85 || codigo == 86) return "❄";
        if (codigo >= 80 && codigo <= 82) return dia ? "🌦" : "🌧";
        if (codigo >= 51) return "🌧";
        return "☁";
    }
}
