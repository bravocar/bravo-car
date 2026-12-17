package br.com.bravo.car;

import java.util.Calendar;
import java.util.TimeZone;

/** Nascer e pôr do sol aproximados (algoritmo da NOAA simplificado, erro de poucos minutos). */
final class Sol {
    private Sol() { }

    /** true se agora é noite no lugar (lat, lon). Usa o fuso do celular. */
    static boolean ehNoite(double lat, double lon, Calendar agora) {
        double[] ns = nascerPor(lat, lon, agora);
        if (ns == null) return false;
        double h = agora.get(Calendar.HOUR_OF_DAY) + agora.get(Calendar.MINUTE) / 60.0;
        // 20 minutos de folga: escurece um pouco depois do pôr e clareia um pouco depois do nascer
        return h < ns[0] + 0.33 || h > ns[1] + 0.33;
    }

    /** {nascer, pôr} em horas locais (ex.: 5.75 = 5h45), ou null em regiões polares. */
    static double[] nascerPor(double lat, double lon, Calendar dia) {
        int n = dia.get(Calendar.DAY_OF_YEAR);
        double gama = 2 * Math.PI / 365 * (n - 1);
        double eqt = 229.18 * (0.000075 + 0.001868 * Math.cos(gama) - 0.032077 * Math.sin(gama)
                - 0.014615 * Math.cos(2 * gama) - 0.040849 * Math.sin(2 * gama));
        double decl = 0.006918 - 0.399912 * Math.cos(gama) + 0.070257 * Math.sin(gama)
                - 0.006758 * Math.cos(2 * gama) + 0.000907 * Math.sin(2 * gama)
                - 0.002697 * Math.cos(3 * gama) + 0.00148 * Math.sin(3 * gama);
        double latR = Math.toRadians(lat);
        double cosHa = Math.cos(Math.toRadians(90.833)) / (Math.cos(latR) * Math.cos(decl))
                - Math.tan(latR) * Math.tan(decl);
        if (cosHa > 1 || cosHa < -1) return null;
        double ha = Math.toDegrees(Math.acos(cosHa));
        TimeZone tz = dia.getTimeZone();
        double fuso = tz.getOffset(dia.getTimeInMillis()) / 3600000.0;
        double nascerMin = 720 - 4 * (lon + ha) - eqt;
        double porMin = 720 - 4 * (lon - ha) - eqt;
        return new double[]{nascerMin / 60.0 + fuso, porMin / 60.0 + fuso};
    }
}
