package id.rizky.cardlearn;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import java.util.List;
import java.util.Locale;

public class FlashcardActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextToSpeech tts;
    private boolean isTtsReady = false;

    private TextView txtMateri, txtIndikator, txtJudulToolbar, txtPetunjukKetuk;
    private CardView cardFlashcard;
    private Button btnBelumPaham, btnPaham;
    private ImageView btnVoice;

    private List<String[]> listKartu;
    private int indeksSekarang = 0;
    private boolean isBagianDepan = true;
    private String namaDekTerpilih = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flashcard);

        aturStatusBar();

        Toolbar toolbar = findViewById(R.id.toolbar_flashcard);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        if (getIntent().hasExtra("NAMA_DEK_TERPILIH")) {
            namaDekTerpilih = getIntent().getStringExtra("NAMA_DEK_TERPILIH");
        }

        txtJudulToolbar = findViewById(R.id.txt_judul_toolbar_flashcard);
        txtMateri = findViewById(R.id.txt_materi);
        txtIndikator = findViewById(R.id.txt_indikator_kartu);
        txtPetunjukKetuk = findViewById(R.id.txt_petunjuk_ketuk);
        cardFlashcard = findViewById(R.id.card_flashcard);
        btnBelumPaham = findViewById(R.id.btn_belum_paham);
        btnPaham = findViewById(R.id.btn_paham);
        btnVoice = findViewById(R.id.btn_voice_flashcard);

        if (txtJudulToolbar != null) txtJudulToolbar.setText(namaDekTerpilih);

        buatAnimasiTekan(btnPaham);
        buatAnimasiTekan(btnBelumPaham);
        buatAnimasiTekan(btnVoice);

        // Inisialisasi TTS
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                isTtsReady = true;
                periksaDanAutoBicara(); // Hanya bersuara otomatis jika diizinkan di Settings
            }
        });

        listKartu = dbHelper.ambilKartuPerNamaDek(namaDekTerpilih);
        if (!listKartu.isEmpty()) {
            indeksSekarang = getSharedPreferences("CardLearnPrefs", MODE_PRIVATE)
                    .getInt("LAST_INDEX_" + namaDekTerpilih, 0);
            tampilkanKartuDasar();
        }

        cardFlashcard.setOnClickListener(v -> {
            if (listKartu.isEmpty()) return;

            // Mengambil teks berdasarkan sisi kartu yang sedang aktif
            String teks = isBagianDepan ? listKartu.get(indeksSekarang)[1] : listKartu.get(indeksSekarang)[0];

            // Efek balik kartu
            cardFlashcard.animate().rotationY(90f).setDuration(180).withEndAction(() -> {
                isBagianDepan = !isBagianDepan;
                if (isBagianDepan) {
                    txtMateri.setText(listKartu.get(indeksSekarang)[0]);
                    txtPetunjukKetuk.setText("Ketuk untuk melihat jawaban");
                    cardFlashcard.setCardBackgroundColor(Color.WHITE);
                } else {
                    txtMateri.setText(listKartu.get(indeksSekarang)[1]);
                    txtPetunjukKetuk.setText("Ketuk untuk melihat soal kembali");
                    cardFlashcard.setCardBackgroundColor(Color.parseColor("#F0FDF4"));
                }
                cardFlashcard.setRotationY(-90f);
                cardFlashcard.animate().rotationY(0f).setDuration(180).start();
            }).start();
        });

        btnPaham.setOnClickListener(v -> handleJawaban(1, "Keren!"));
        btnBelumPaham.setOnClickListener(v -> handleJawaban(0, "Coba lagi nanti!"));

        // 1. TOMBOL MIKROFON (MANUAL): Tetap bersuara kapan pun diklik tanpa cek SharedPreferences
        btnVoice.setOnClickListener(v -> bacaTeksSaatIni(txtMateri.getText().toString()));
    }

    private void aturStatusBar() {
        int modeGelapSistem = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (modeGelapSistem == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
                getWindow().setStatusBarColor(Color.BLACK);
                getWindow().getDecorView().setSystemUiVisibility(0);
            } else {
                getWindow().setStatusBarColor(Color.WHITE);
                getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(modeGelapSistem == android.content.res.Configuration.UI_MODE_NIGHT_YES ? Color.BLACK : Color.parseColor("#E2E8F0"));
        }
    }

    private void handleJawaban(int status, String pesan) {
        if (listKartu.isEmpty()) return;
        dbHelper.updateStatusKartu(listKartu.get(indeksSekarang)[0], status);
        if (indeksSekarang < listKartu.size() - 1) {
            indeksSekarang++;
            getSharedPreferences("CardLearnPrefs", MODE_PRIVATE).edit().putInt("LAST_INDEX_" + namaDekTerpilih, indeksSekarang).apply();
            isBagianDepan = true;
            tampilkanKartuDasar();
            periksaDanAutoBicara(); // Cek sensor otomatis untuk kartu baru
            Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show();
        }
    }

    // 2. FUNGSI UTAMA SUARA: Langsung bicara selama mesin TTS siap
    private void bacaTeksSaatIni(String teks) {
        if (isTtsReady) {
            if (namaDekTerpilih.toLowerCase().contains("jepang")) {
                tts.setLanguage(Locale.JAPANESE);
            } else {
                tts.setLanguage(new Locale("id", "ID"));
            }
            tts.speak(teks, TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    // 3. FUNGSI OTOMATIS KARTU: Di sini letak pengecekan SharedPreferences (Setting aktif atau tidak)
    private void periksaDanAutoBicara() {
        boolean isAutoTtsAktif = getSharedPreferences("CardLearnPrefs", MODE_PRIVATE).getBoolean("KEY_AUTO_TTS", false);

        // Hanya panggil suara secara otomatis jika kartu ada DAN fitur Auto-TTS di-aktifkan pengguna
        if (!listKartu.isEmpty() && isAutoTtsAktif) {
            bacaTeksSaatIni(listKartu.get(indeksSekarang)[0]);
        }
    }

    private void tampilkanKartuDasar() {
        cardFlashcard.setCardBackgroundColor(Color.WHITE);
        txtMateri.setText(listKartu.get(indeksSekarang)[0]);
        txtIndikator.setText((indeksSekarang + 1) + " / " + listKartu.size());
    }

    private void buatAnimasiTekan(View view) {
        if (view == null) return;
        view.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) v.animate().scaleX(0.94f).scaleY(0.94f).setDuration(80).start();
            else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(80).start();
            return false;
        });
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}