package id.rizky.cardlearn;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar; // 👈 Kunci perbaikannya ada di sini!
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView txtProgress;
    private ListView listViewDek;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // STATUS BAR DINAMIS: Mengikuti Mode Gelap/Terang dari Sistem HP
        int modeGelapSistem = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            if (modeGelapSistem == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
                getWindow().setStatusBarColor(android.graphics.Color.BLACK);
                getWindow().getDecorView().setSystemUiVisibility(0);
            } else {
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
        txtProgress = findViewById(R.id.txt_progress_day);
        listViewDek = findViewById(R.id.list_view_dek);

        updateProgressTampilan();

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.inflateMenu(R.menu.main_menu);
            toolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
                @Override
                public boolean onMenuItemClick(MenuItem item) {
                    int id = item.getItemId();
                    if (id == R.id.menu_stats) {
                        tampilkanDialogStatistik();
                        return true;

                    } else if (id == R.id.menu_guide) {
                        tampilkanDialogPanduan();
                        return true;
                    } else if (id == R.id.menu_about) {
                        tampilkanDialogTentang();
                        return true;
                    }
                    return false;
                }
            });
        }

        ImageView btnAccess = findViewById(R.id.btn_accessibility_global);
        if (btnAccess != null) {
            buatAnimasiTekan(btnAccess);
            btnAccess.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(MainActivity.this, SettingsActivity.class));
                }
            });
        }

        View fabAdd = findViewById(R.id.fab_add);
        if (fabAdd != null) {
            buatAnimasiTekan(fabAdd);
            fabAdd.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(MainActivity.this, AddCardActivity.class));
                }
            });
        }
    }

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

    @Override
    protected void onResume() {
        super.onResume();
        updateProgressTampilan();
    }

    private void updateProgressTampilan() {
        int totalKartu = (dbHelper != null) ? dbHelper.hitungTotalKartu() : 0;
        int kartuDikuasai = (dbHelper != null) ? dbHelper.hitungKartuDikuasai() : 0;

        int persentase = (totalKartu > 0) ? (kartuDikuasai * 100 / totalKartu) : 0;

        if (txtProgress != null) {
            String textFormated = "Progres belajar: <font color='#D69E2E'><b>" + persentase + "% selesai.</b></font>";
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                txtProgress.setText(Html.fromHtml(textFormated, Html.FROM_HTML_MODE_LEGACY));
            } else {
                txtProgress.setText(Html.fromHtml(textFormated));
            }
        }

        if (dbHelper != null && listViewDek != null) {
            final List<String> daftarDek = dbHelper.ambilSemuaDek();
            AdapterDekKustom adapter = new AdapterDekKustom(this, daftarDek);
            listViewDek.setAdapter(adapter);

            listViewDek.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    try {
                        String namaDek = daftarDek.get(position);
                        Intent intent = new Intent(MainActivity.this, FlashcardActivity.class);
                        intent.putExtra("NAMA_DEK_TERPILIH", namaDek);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "Gagal membuka Flashcard: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        e.printStackTrace();
                    }
                }
            });

            listViewDek.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
                @Override
                public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                    final String namaDek = daftarDek.get(position);

                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Hapus Dek Belajar")
                            .setMessage("Apakah Anda yakin ingin menghapus dek \"" + namaDek + "\" beserta seluruh kartu di dalamnya?")
                            .setPositiveButton("Hapus", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    if (dbHelper != null) {
                                        boolean berhasil = dbHelper.hapusDekManual(namaDek);
                                        if (berhasil) {
                                            Toast.makeText(MainActivity.this, "Dek berhasil dihapus", Toast.LENGTH_SHORT).show();
                                            updateProgressTampilan();
                                        } else {
                                            Toast.makeText(MainActivity.this, "Gagal menghapus dek", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                }
                            })
                            .setNegativeButton("Batal", null)
                            .show();

                    return true;
                }
            });
        }
    }

    private class AdapterDekKustom extends ArrayAdapter<String> {
        private Context konteks;
        private List<String> listDek;

        public AdapterDekKustom(Context context, List<String> objects) {
            super(context, R.layout.item_dek, objects);
            this.konteks = context;
            this.listDek = objects;
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(konteks).inflate(R.layout.item_dek, parent, false);
            }

            String namaDek = listDek.get(position);

            TextView txtNamaDek = convertView.findViewById(R.id.txt_nama_dek_item);
            TextView txtJumlahKartu = convertView.findViewById(R.id.txt_jumlah_kartu_item);

            if (txtNamaDek != null) txtNamaDek.setText(namaDek);

            if (dbHelper != null && txtJumlahKartu != null) {
                int jumlahIsi = dbHelper.hitungKartuPerNamaDek(namaDek);
                txtJumlahKartu.setText(jumlahIsi + " Kartu");
            }

            return convertView;
        }
    }

    private void tampilkanDialogEkspor() {
        new AlertDialog.Builder(this)
                .setTitle("Ekspor Materi Berhasil")
                .setMessage("Data berhasil dicadangkan ke penyimpanan lokal:\n\n📂 /Download/CardLearn_Backup.txt")
                .setPositiveButton("Oke", null)
                .show();
    }

    private void tampilkanDialogStatistik() {
        int totalDek = (dbHelper != null) ? dbHelper.ambilSemuaDek().size() : 0;
        int totalKartu = (dbHelper != null) ? dbHelper.hitungTotalKartu() : 0;
        int kartuDikuasai = (dbHelper != null) ? dbHelper.hitungKartuDikuasai() : 0;
        int kartuBelumPaham = totalKartu - kartuDikuasai;

        int persentase = (totalKartu > 0) ? (kartuDikuasai * 100 / totalKartu) : 0;

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_stats, null);

        TextView txtStatsPercent = dialogView.findViewById(R.id.txt_stats_percent);
        TextView txtPahamCount = dialogView.findViewById(R.id.txt_stats_paham_count);
        TextView txtBelumPahamCount = dialogView.findViewById(R.id.txt_stats_belum_paham_count);
        TextView txtTotalDek = dialogView.findViewById(R.id.txt_stats_total_dek);
        TextView txtTotalKartu = dialogView.findViewById(R.id.txt_stats_total_kartu);

        ProgressBar barPaham = dialogView.findViewById(R.id.bar_paham);
        ProgressBar barBelumPaham = dialogView.findViewById(R.id.bar_belum_paham);

        if (txtStatsPercent != null) txtStatsPercent.setText(persentase + "%");
        if (txtPahamCount != null) txtPahamCount.setText(kartuDikuasai + " Kartu");
        if (txtBelumPahamCount != null) txtBelumPahamCount.setText(kartuBelumPaham + " Kartu");
        if (txtTotalDek != null) txtTotalDek.setText("📁 Total Dek Kategori: " + totalDek + " Kelompok");
        if (txtTotalKartu != null) txtTotalKartu.setText("📇 Total Kartu Belajar: " + totalKartu + " Lembar");

        if (barPaham != null) {
            barPaham.setMax(totalKartu > 0 ? totalKartu : 100);
            barPaham.setProgress(kartuDikuasai);
        }
        if (barBelumPaham != null) {
            barBelumPaham.setMax(totalKartu > 0 ? totalKartu : 100);
            barBelumPaham.setProgress(kartuBelumPaham);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Statistik Perkembangan Belajar")
                .setView(dialogView)
                .setPositiveButton("Selesai", null)
                .create();

        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(android.graphics.Color.parseColor("#10B981"));
    }

    private void tampilkanDialogPanduan() {
        new AlertDialog.Builder(this)
                .setTitle("Panduan Format File Impor")
                .setMessage("Gunakan pemisah tanda titik koma (;) pada file teks (.txt) Anda:\n\nPertanyaan;Jawaban")
                .setPositiveButton("Paham", null)
                .show();
    }

    private void tampilkanDialogTentang() {
        new AlertDialog.Builder(this)
                .setTitle("Tentang Card Learn")
                .setMessage("Aplikasi Card Learn v1.0\n\nSistem flashcard pembelajaran interaktif inklusif (Text-to-speech untuk kenyamanan semua kategori pengguna.\n\n By Rizky Ichwan Purnama - 06 TPLE 009")
                .setPositiveButton("Selesai", null)
                .show();
    }
}