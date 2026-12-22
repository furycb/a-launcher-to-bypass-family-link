package com.example.minilauncher;

import android.app.Activity;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String PREFS = "launcher_settings";
    private static final String LANGUAGE_KEY = "language";
    private String language = "en";
    private boolean settingInitialSelection = true;
    private Button browser, roblox, chess, whatsapp;
    private TextView title, subtitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        language = prefs.getString(LANGUAGE_KEY, "en");

        browser = findViewById(R.id.browserButton);
        roblox = findViewById(R.id.robloxButton);
        chess = findViewById(R.id.chessButton);
        whatsapp = findViewById(R.id.whatsappButton);
        title = findViewById(R.id.titleText);
        subtitle = findViewById(R.id.subtitleText);

        browser.setOnClickListener(v -> startActivity(new Intent(this, BrowserActivity.class)));
        roblox.setOnClickListener(v -> openAppOrUrl("com.roblox.client", "https://www.roblox.com"));
        chess.setOnClickListener(v -> openUrl("https://www.chess.com"));
        whatsapp.setOnClickListener(v -> openAppOrUrl("com.whatsapp", "https://www.whatsapp.com"));

        Spinner languageSpinner = findViewById(R.id.languageSpinner);
        String[] languages = {"English", "Français", "Español"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, languages);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        languageSpinner.setAdapter(adapter);
        languageSpinner.setSelection(language.equals("fr") ? 1 : language.equals("es") ? 2 : 0);
        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (settingInitialSelection) { settingInitialSelection = false; return; }
                language = position == 1 ? "fr" : position == 2 ? "es" : "en";
                prefs.edit().putString(LANGUAGE_KEY, language).apply();
                updateTexts();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        updateTexts();
    }

    private void updateTexts() {
        if ("fr".equals(language)) {
            title.setText("Mini Launcher"); subtitle.setText("Choisis une application");
            browser.setText("Navigateur"); roblox.setText("Roblox"); chess.setText("Chess.com"); whatsapp.setText("WhatsApp");
        } else if ("es".equals(language)) {
            title.setText("Mini Launcher"); subtitle.setText("Elige una aplicación");
            browser.setText("Navegador"); roblox.setText("Roblox"); chess.setText("Chess.com"); whatsapp.setText("WhatsApp");
        } else {
            title.setText("Mini Launcher"); subtitle.setText("Choose an app");
            browser.setText("Browser"); roblox.setText("Roblox"); chess.setText("Chess.com"); whatsapp.setText("WhatsApp");
        }
    }

    private void openUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        try { startActivity(intent); }
        catch (ActivityNotFoundException e) {
            String message = "fr".equals(language) ? "Aucun navigateur trouvé." : "es".equals(language) ? "No se encontró ningún navegador." : "No browser found.";
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }

    private void openAppOrUrl(String packageName, String fallbackUrl) {
        Intent launchIntent = getPackageManager().getLaunchIntentForPackage(packageName);
        if (launchIntent != null) {
            try { startActivity(launchIntent); return; }
            catch (ActivityNotFoundException ignored) { }
        }
        openUrl(fallbackUrl);
    }
}
