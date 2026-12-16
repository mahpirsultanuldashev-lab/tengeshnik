package com.example.projjx;

import android.content.SharedPreferences;
import org.json.JSONObject;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

final class Rates {
    static final String[] CODES = {"USD", "EUR", "RUB"};
    private static final String[] EXAMPLES = {"500", "550", "5"};

    static BigDecimal get(SharedPreferences prefs, int index) {
        return new BigDecimal(prefs.getString(CODES[index], EXAMPLES[index]));
    }

    // Сервер возвращает количество валюты за 1 тенге. Нам нужен обратный курс.
    static void update(SharedPreferences prefs) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(BuildConfig.API_URL).openConnection();
        connection.setConnectTimeout(6000);
        connection.setReadTimeout(6000);
        try (Scanner reader = new Scanner(connection.getInputStream(), "UTF-8")) {
            JSONObject data = new JSONObject(reader.useDelimiter("\\A").next());
            JSONObject prices = data.getJSONObject("kzt");
            SharedPreferences.Editor save = prefs.edit();
            for (String code : CODES) {
                String key = code.toLowerCase(java.util.Locale.ROOT);
                BigDecimal value = new BigDecimal(prices.getString(key));
                if (value.signum() <= 0) throw new IllegalArgumentException();
                BigDecimal rate = BigDecimal.ONE.divide(value, 6, RoundingMode.HALF_UP);
                if (rate.signum() <= 0) throw new IllegalArgumentException();
                save.putString(code, rate.toPlainString());
            }
            // Сохраняем только полный набор из трёх курсов.
            save.putString("date", java.time.LocalDate.parse(data.getString("date")).toString()).apply();
        } finally {
            connection.disconnect();
        }
    }
}
