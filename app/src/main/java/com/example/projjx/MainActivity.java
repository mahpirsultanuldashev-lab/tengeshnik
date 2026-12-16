package com.example.projjx;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private EditText amount;
    private TextView result, from, to, rate, date;
    private Button[] currencies;
    private Button refresh;
    private SharedPreferences prefs;
    private int selected = 0;
    private boolean fromTenge = true;
    private final DecimalFormat money = new DecimalFormat("#,##0.00",
            DecimalFormatSymbols.getInstance(Locale.forLanguageTag("ru-KZ")));

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        amount = findViewById(R.id.amount);
        result = findViewById(R.id.result);
        from = findViewById(R.id.from);
        to = findViewById(R.id.to);
        rate = findViewById(R.id.rate);
        date = findViewById(R.id.date);
        refresh = findViewById(R.id.refresh);
        currencies = new Button[]{findViewById(R.id.usd), findViewById(R.id.eur), findViewById(R.id.rub)};
        prefs = getSharedPreferences("rates", MODE_PRIVATE);
        if (state == null) {
            amount.setText(String.valueOf(10000));
        } else {
            selected = state.getInt("selected");
            fromTenge = state.getBoolean("fromTenge");
        }

        for (int i = 0; i < currencies.length; i++) {
            int index = i;
            currencies[i].setOnClickListener(v -> {
                selected = index;
                calculate();
            });
        }
        findViewById(R.id.swap).setOnClickListener(v -> {
            fromTenge = !fromTenge;
            calculate();
        });
        findViewById(R.id.small).setOnClickListener(v -> amount.setText(String.valueOf(1000)));
        findViewById(R.id.medium).setOnClickListener(v -> amount.setText(String.valueOf(5000)));
        findViewById(R.id.large).setOnClickListener(v -> amount.setText(String.valueOf(10000)));
        refresh.setOnClickListener(v -> updateRates());
        amount.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable text) { calculate(); }
        });
        Monitoring.start(this);
        calculate();
    }

    private void calculate() {
        String code = Rates.CODES[selected];
        BigDecimal price = Rates.get(prefs, selected);
        for (int i = 0; i < currencies.length; i++) {
            currencies[i].setSelected(i == selected);
        }
        from.setText(fromTenge ? "KZT" : code);
        to.setText(fromTenge ? code : "KZT");
        rate.setText(getString(R.string.rate, code, money.format(price)));
        String day = prefs.getString("date", null);
        date.setText(day == null ? getString(R.string.sample) : getString(R.string.dated, day));

        String text = amount.getText().toString();
        try {
            result.setText(text.isEmpty() ? "—" : money.format(Converter.convert(text, price, fromTenge)));
        } catch (IllegalArgumentException error) {
            result.setText(R.string.invalid);
        }
    }

    // Интернет работает в отдельном потоке, чтобы экран не зависал.
    private void updateRates() {
        refresh.setEnabled(false);
        refresh.setText(R.string.loading);
        new Thread(() -> {
            try {
                Rates.update(prefs);
            } catch (Exception error) {
                runOnUiThread(() -> Toast.makeText(this, R.string.failed, Toast.LENGTH_LONG).show());
            }
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                refresh.setEnabled(true);
                refresh.setText(R.string.refresh);
                calculate();
            });
        }).start();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("selected", selected);
        state.putBoolean("fromTenge", fromTenge);
    }
}
