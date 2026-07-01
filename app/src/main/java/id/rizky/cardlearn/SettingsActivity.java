package id.rizky.cardlearn;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.widget.SwitchCompat; // Pastikan import ini benar

public class SettingsActivity extends AppCompatActivity {

    private SwitchCompat switchAutoTts; // Menggunakan SwitchCompat bukan Switch
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        aturStatusBar();

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar_settings);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Pengaturan");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Inisialisasi UI
        LinearLayout layoutRoot = findViewById(R.id.layout_root_settings);
        TextView txtHeader = findViewById(R.id.txt_setting_header);
        TextView txtLabelTts = findViewById(R.id.txt_label_auto_tts);
        TextView txtDescTts = findViewById(R.id.txt_desc_auto_tts);

        // Casting ke SwitchCompat sesuai tipe di XML
        switchAutoTts = findViewById(R.id.switch_auto_tts);

        // Styling manual
        if (layoutRoot != null) layoutRoot.setBackgroundColor(Color.WHITE);

        int warnaTeksTegas = Color.parseColor("#1E293B");
        int warnaTeksSekunder = Color.parseColor("#64748B");

        if (txtHeader != null) txtHeader.setTextColor(warnaTeksSekunder);
        if (txtLabelTts != null) txtLabelTts.setTextColor(warnaTeksTegas);
        if (txtDescTts != null) txtDescTts.setTextColor(warnaTeksSekunder);

        // SharedPreferences Logic
        sharedPreferences = getSharedPreferences("CardLearnPrefs", MODE_PRIVATE);

        // Pastikan switch sinkron dengan data tersimpan
        switchAutoTts.setChecked(sharedPreferences.getBoolean("KEY_AUTO_TTS", false));

        switchAutoTts.setOnCheckedChangeListener((buttonView, isChecked) ->
                sharedPreferences.edit().putBoolean("KEY_AUTO_TTS", isChecked).apply()
        );
    }

    private void aturStatusBar() {
        int mode = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            View decor = getWindow().getDecorView();
            if (mode == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
                getWindow().setStatusBarColor(Color.BLACK);
            } else {
                getWindow().setStatusBarColor(Color.WHITE);
                decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }
    }
}