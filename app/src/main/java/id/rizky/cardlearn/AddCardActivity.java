package id.rizky.cardlearn; // 👈 Sesuaikan dengan nama package proyekmu

import android.content.DialogInterface;
import android.net.Uri;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;

public class AddCardActivity extends AppCompatActivity {

    private AutoCompleteTextView spinnerDek;
    private MaterialButton btnTambahDekManual, btnHapusDekManual, btnAutoImport;
    private TextInputEditText inputDepan, inputBelakang;
    private TextView btnCancel, btnSave;
    private DatabaseHelper dbHelper;
    private ArrayAdapter<String> adapter;
    private ActivityResultLauncher<String> filePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 1. Kunci menu bawah tetap ke tema Light (Terang)
        setTheme(com.google.android.material.R.style.Theme_MaterialComponents_Light_NoActionBar);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_card);

        // 2. STATUS BAR DINAMIS: Mengikuti Mode Gelap/Terang dari Sistem HP
        int modeGelapSistem = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            if (modeGelapSistem == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
                // Jika HP masuk Mode Gelap -> Status Bar jadi HITAM, Ikon otomatis jadi PUTIH
                getWindow().setStatusBarColor(android.graphics.Color.BLACK);
                getWindow().getDecorView().setSystemUiVisibility(0);
            } else {
                // Jika HP masuk Mode Terang -> Status Bar jadi PUTIH, Ikon otomatis jadi GELAP
                getWindow().setStatusBarColor(android.graphics.Color.WHITE);
                getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            if (modeGelapSistem == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
                getWindow().setStatusBarColor(android.graphics.Color.BLACK);
            } else {
                getWindow().setStatusBarColor(android.graphics.Color.parseColor("#E2E8F0"));
            }
        }

        dbHelper = new DatabaseHelper(this);

        spinnerDek = findViewById(R.id.spinner_dek);
        btnTambahDekManual = findViewById(R.id.btn_tambah_dek_manual);
        btnHapusDekManual = findViewById(R.id.btn_hapus_dek_manual);
        btnAutoImport = findViewById(R.id.btn_auto_import);
        inputDepan = findViewById(R.id.input_depan);
        inputBelakang = findViewById(R.id.input_belakang);
        btnCancel = findViewById(R.id.btn_cancel);
        btnSave = findViewById(R.id.btn_save);

        // Pasang Efek Animasi Membal ke Semua Tombol
        buatAnimasiTekan(btnCancel);
        buatAnimasiTekan(btnSave);
        buatAnimasiTekan(btnTambahDekManual);
        buatAnimasiTekan(btnHapusDekManual);
        buatAnimasiTekan(btnAutoImport);

        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        prosesImporFileTxt(uri);
                    }
                }
        );

        refreshSpinnerDek();

        btnTambahDekManual.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tampilkanDialogTambahDek();
            }
        });

        btnHapusDekManual.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tampilkanDialogHapusDek();
            }
        });

        btnAutoImport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (spinnerDek.getText().toString().isEmpty()) {
                    Toast.makeText(AddCardActivity.this, "Silakan pilih atau buat dek kategori terlebih dahulu!", Toast.LENGTH_SHORT).show();
                    return;
                }
                filePickerLauncher.launch("text/plain");
            }
        });

        btnCancel.setOnClickListener(v -> finish());
        btnSave.setOnClickListener(v -> simpanKartuBaru());
    }

    // Fungsi Animasi Bounce saat Ditekan
    private void buatAnimasiTekan(View view) {
        view.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(80).start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(80).start();
                        break;
                }
                return false;
            }
        });
    }

    private void refreshSpinnerDek() {
        List<String> daftarDek = dbHelper.ambilSemuaDek();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, daftarDek);
        spinnerDek.setAdapter(adapter);
    }

    private void prosesImporFileTxt(Uri uri) {
        try {
            String dekTerpilih = spinnerDek.getText().toString();
            int idDek = dbHelper.ambilIdDekBerdasarkanNama(dekTerpilih);

            InputStream inputStream = getContentResolver().openInputStream(uri);
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

            String baris;
            int jumlahTerimpor = 0;

            while ((baris = reader.readLine()) != null) {
                if (baris.trim().isEmpty()) continue;

                if (baris.contains(";")) {
                    String[] potongan = baris.split(";");
                    if (potongan.length >= 2) {
                        String depan = potongan[0].trim();
                        String belakang = potongan[1].trim();

                        boolean suksesInsert = dbHelper.tambahKartu(depan, belakang, idDek);
                        if (suksesInsert) {
                            jumlahTerimpor++;
                        }
                    }
                }
            }

            reader.close();
            inputStream.close();

            Toast.makeText(this, "Berhasil mengimpor " + jumlahTerimpor + " kartu ke dek '" + dekTerpilih + "'!", Toast.LENGTH_LONG).show();
            finish();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Gagal memproses file .txt: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void tampilkanDialogTambahDek() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_deck, null);
        final com.google.android.material.textfield.TextInputEditText inputNamaDek =
                dialogView.findViewById(R.id.input_nama_dek_dialog);

        androidx.appcompat.app.AlertDialog dialog = new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle("Tambah Dek Kategori Baru")
                .setView(dialogView)
                .setPositiveButton("Simpan", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int which) {
                        String namaBaru = inputNamaDek.getText().toString().trim();
                        if (!namaBaru.isEmpty()) {
                            boolean sukses = dbHelper.tambahDekManual(namaBaru);
                            if (sukses) {
                                Toast.makeText(AddCardActivity.this, "Dek '" + namaBaru + "' berhasil dibuat!", Toast.LENGTH_SHORT).show();
                                refreshSpinnerDek();
                                spinnerDek.setText(namaBaru, false);
                            }
                        } else {
                            Toast.makeText(AddCardActivity.this, "Nama dek tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Batal", null)
                .create();

        dialog.show();

        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setTextColor(android.graphics.Color.parseColor("#10B981"));
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(android.graphics.Color.parseColor("#10B981"));
    }

    private void tampilkanDialogHapusDek() {
        List<String> daftarDek = dbHelper.ambilSemuaDek();

        if (daftarDek == null || daftarDek.isEmpty()) {
            Toast.makeText(this, "Tidak ada dek yang dapat dihapus!", Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayAdapter<String> dialogAdapter = new ArrayAdapter<>(
                this,
                R.layout.item_dialog_deck,
                R.id.text_nama_dek,
                daftarDek
        );

        androidx.appcompat.app.AlertDialog listDialog = new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle("Pilih Dek yang Ingin Dihapus")
                .setAdapter(dialogAdapter, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String dekYangDipilih = daftarDek.get(which);

                        androidx.appcompat.app.AlertDialog confDialog = new com.google.android.material.dialog.MaterialAlertDialogBuilder(AddCardActivity.this)
                                .setTitle("Konfirmasi Hapus")
                                .setMessage("Apakah Anda yakin ingin menghapus dek '" + dekYangDipilih + "' beserta seluruh kartu di dalamnya?")
                                .setPositiveButton("Ya, Hapus", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialogConf, int whichConf) {
                                        boolean sukses = dbHelper.hapusDekManual(dekYangDipilih);
                                        if (sukses) {
                                            Toast.makeText(AddCardActivity.this, "Dek berhasil dihapus!", Toast.LENGTH_SHORT).show();
                                            refreshSpinnerDek();

                                            if (spinnerDek.getText().toString().equals(dekYangDipilih)) {
                                                spinnerDek.setText("", false);
                                            }
                                        } else {
                                            Toast.makeText(AddCardActivity.this, "Gagal menghapus dek!", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                })
                                .setNegativeButton("Batal", null)
                                .create();

                        confDialog.show();

                        confDialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                                .setTextColor(android.graphics.Color.parseColor("#10B981"));
                        confDialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE)
                                .setTextColor(android.graphics.Color.parseColor("#10B981"));
                    }
                })
                .setNegativeButton("Tutup", null)
                .create();

        listDialog.show();

        listDialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(android.graphics.Color.parseColor("#10B981"));
    }

    private void simpanKartuBaru() {
        String depan = inputDepan.getText().toString().trim();
        String belakang = inputBelakang.getText().toString().trim();

        if (spinnerDek.getText().toString().isEmpty()) {
            Toast.makeText(this, "Silakan buat dek kategori terlebih dahulu!", Toast.LENGTH_SHORT).show();
            return;
        }

        String dekTerpilih = spinnerDek.getText().toString();

        if (depan.isEmpty() || belakang.isEmpty()) {
            Toast.makeText(this, "Sisi depan dan belakang kartu wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        int idDek = dbHelper.ambilIdDekBerdasarkanNama(dekTerpilih);
        boolean sukses = dbHelper.tambahKartu(depan, belakang, idDek);

        if (sukses) {
            Toast.makeText(this, "Kartu berhasil disimpan!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Gagal menyimpan kartu!", Toast.LENGTH_SHORT).show();
        }
    }
}