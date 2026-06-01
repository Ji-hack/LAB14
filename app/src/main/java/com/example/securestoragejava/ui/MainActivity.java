package com.example.securestoragejava.ui;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.securestoragejava.R;
import com.example.securestoragejava.cache.CacheStore;
import com.example.securestoragejava.files.InternalTextStore;
import com.example.securestoragejava.files.StudentsJsonStore;
import com.example.securestoragejava.model.Student;
import com.example.securestoragejava.prefs.AppPrefs;
import com.example.securestoragejava.prefs.SecurePrefs;

import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String LOG_TAG = "StorageDemoApp";
    private static final List<String> SUPPORTED_LOCALES = Arrays.asList("fr", "en", "ar");

    private EditText nameField;
    private EditText tokenField;
    private Spinner  localeSpinner;
    private Switch   themeSwitch;
    private TextView resultDisplay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initViews();
        setupLocaleSpinner();
        attachListeners();
        loadCurrentSession();
    }

    private void initViews() {
        nameField     = findViewById(R.id.etName);
        tokenField    = findViewById(R.id.etToken);
        localeSpinner = findViewById(R.id.spLang);
        themeSwitch   = findViewById(R.id.swDark);
        resultDisplay = findViewById(R.id.tvResult);
    }

    private void setupLocaleSpinner() {
        localeSpinner.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, SUPPORTED_LOCALES));
    }

    private void attachListeners() {
        ((Button) findViewById(R.id.btnSavePrefs)).setOnClickListener(v -> saveUserSettings());
        ((Button) findViewById(R.id.btnLoadPrefs)).setOnClickListener(v -> loadCurrentSession());
        ((Button) findViewById(R.id.btnSaveJson )).setOnClickListener(v -> writeStudentData());
        ((Button) findViewById(R.id.btnLoadJson )).setOnClickListener(v -> readStudentData());
        ((Button) findViewById(R.id.btnClear    )).setOnClickListener(v -> clearAllStorage());
    }

    // ── Preferences ─────────────────────────────────────────────────────────

    private void saveUserSettings() {
        String username = nameField.getText().toString().trim();
        String locale   = SUPPORTED_LOCALES.get(Math.max(0, localeSpinner.getSelectedItemPosition()));
        String theme    = themeSwitch.isChecked() ? "dark" : "light";

        boolean ok = AppPrefs.save(this, username, locale, theme, false);

        String rawToken = tokenField.getText().toString();
        if (!rawToken.isEmpty()) {
            try {
                SecurePrefs.saveToken(this, rawToken);
            } catch (Exception ex) {
                display("⚠ Encryption error: " + ex.getMessage());
                return;
            }
        }

        snapshotToCache(username, locale, theme);
        Log.d(LOG_TAG, "Settings saved ok=" + ok + " user=" + username + " locale=" + locale);

        display("✔ Settings saved\n"
                + "User   : " + username + "\n"
                + "Locale : " + locale   + "\n"
                + "Theme  : " + theme    + "\n"
                + "Token  : " + (rawToken.isEmpty() ? "unchanged" : "encrypted ✔"));
    }

    private void loadCurrentSession() {
        AppPrefs.Config cfg = AppPrefs.load(this);

        nameField.setText(cfg.name);
        themeSwitch.setChecked("dark".equals(cfg.theme));
        int idx = SUPPORTED_LOCALES.indexOf(cfg.locale);
        localeSpinner.setSelection(idx >= 0 ? idx : 0);

        int tokenLen = 0;
        try {
            String t = SecurePrefs.loadToken(this);
            tokenLen = (t != null) ? t.length() : 0;
        } catch (Exception ignored) {}

        Log.d(LOG_TAG, "Session loaded user=" + cfg.name + " tokenLen=" + tokenLen);
        display("↺ Session loaded\n"
                + "User   : " + cfg.name   + "\n"
                + "Locale : " + cfg.locale + "\n"
                + "Theme  : " + cfg.theme  + "\n"
                + "Token  : " + (tokenLen > 0 ? tokenLen + " chars (encrypted)" : "none"));
    }

    // ── JSON file ────────────────────────────────────────────────────────────

    private void writeStudentData() {
        List<Student> roster = Arrays.asList(
                Student.build(1, "Amina",   20),
                Student.build(2, "Karim",   21),
                Student.build(3, "Nadia",   19),
                Student.build(4, "Hamza",   22)
        );

        try {
            StudentsJsonStore.save(this, roster);
            InternalTextStore.writeUtf8(this, "memo.txt",
                    "Export done — " + roster.size() + " students.");
        } catch (Exception ex) {
            display("⚠ Export failed: " + ex.getMessage());
            return;
        }

        Log.d(LOG_TAG, "JSON export: " + roster.size() + " records");
        display("✔ JSON export successful\n" + roster.size() + " students written.");
    }

    private void readStudentData() {
        List<Student> roster = StudentsJsonStore.load(this);

        String memo = "(no memo)";
        try { memo = InternalTextStore.readUtf8(this, "memo.txt"); }
        catch (Exception ignored) {}

        StringBuilder sb = new StringBuilder("↺ JSON import\n")
                .append("Memo    : ").append(memo).append("\n")
                .append("Records : ").append(roster.size()).append("\n\n");

        for (Student s : roster) {
            sb.append("  #").append(s.id)
                    .append("  ").append(s.name)
                    .append(" (").append(s.age).append(" yrs)\n");
        }

        Log.d(LOG_TAG, "JSON import: " + roster.size() + " records");
        display(sb.toString());
    }

    // ── Wipe ─────────────────────────────────────────────────────────────────

    private void clearAllStorage() {
        AppPrefs.clear(this);
        try { SecurePrefs.clear(this); } catch (Exception ignored) {}
        StudentsJsonStore.delete(this);
        InternalTextStore.delete(this, "memo.txt");
        int purged = CacheStore.purge(this);

        nameField.setText("");
        tokenField.setText("");
        themeSwitch.setChecked(false);
        localeSpinner.setSelection(0);

        Log.d(LOG_TAG, "Full wipe done — cache files removed: " + purged);
        display("🗑 All storage cleared\n"
                + "Preferences     : removed\n"
                + "Encrypted token : removed\n"
                + "students.json   : deleted\n"
                + "memo.txt        : deleted\n"
                + "Cache purged    : " + purged + " file(s)");
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void display(String msg) {
        resultDisplay.setText(msg);
    }

    private void snapshotToCache(String name, String locale, String theme) {
        try {
            CacheStore.write(this, "ui_snapshot.txt",
                    "user=" + name + " | locale=" + locale + " | theme=" + theme);
        } catch (Exception ignored) {}
    }
}
