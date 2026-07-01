package id.rizky.cardlearn;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "cardlearn.db";

    // 🌟 VURSI DINAIKKAN KE 3: Agar sistem otomatis memicu onUpgrade dan menghapus data bawaan lama
    private static final int DATABASE_VERSION = 3;

    // Struktur Tabel 1: Kategori Dek
    private static final String TABLE_DEK = "tabel_dek";
    private static final String KEY_DEK_ID = "id";
    private static final String KEY_DEK_NAMA = "nama_dek";

    // Struktur Tabel 2: Kartu Flashcard
    private static final String TABLE_KARTU = "tabel_kartu";
    private static final String KEY_KARTU_ID = "id";
    private static final String KEY_PERTANYAAN = "pertanyaan";
    private static final String KEY_JAWABAN = "jawaban";
    private static final String KEY_ID_DEK = "id_dek";
    private static final String KEY_STATUS = "status";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Membuat tabel kategori dek
        String CREATE_TABLE_DEK = "CREATE TABLE " + TABLE_DEK + "("
                + KEY_DEK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_DEK_NAMA + " TEXT UNIQUE" + ")";
        db.execSQL(CREATE_TABLE_DEK);

        // 2. Membuat tabel kartu dengan kolom status progres
        String CREATE_TABLE_KARTU = "CREATE TABLE " + TABLE_KARTU + "("
                + KEY_KARTU_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_PERTANYAAN + " TEXT,"
                + KEY_JAWABAN + " TEXT,"
                + KEY_ID_DEK + " INTEGER,"
                + KEY_STATUS + " INTEGER DEFAULT 0" + ")";
        db.execSQL(CREATE_TABLE_KARTU);

        // ❌ DATA SEEDING KOSAKATA JEPANG SUDAH DIHAPUS TOTAL DARI SINI
        // Sekarang database bener-bener kosong dan siap menerima input manual
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_KARTU);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DEK);
        onCreate(db);
    }

    // Menambah Dek Baru (Dipakai di AddCardActivity)
    public boolean tambahDekManual(String namaDek) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_DEK_NAMA, namaDek);
        long hasil = db.insert(TABLE_DEK, null, values);
        return hasil != -1;
    }

    // Mengambil ID Dek Berdasarkan Namanya (Dipakai di AddCardActivity)
    public int ambilIdDekBerdasarkanNama(String namaDek) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + KEY_DEK_ID + " FROM " + TABLE_DEK + " WHERE " + KEY_DEK_NAMA + " = ?", new String[]{namaDek});
        int id = -1;
        if (cursor.moveToFirst()) {
            id = cursor.getInt(0);
        }
        cursor.close();
        return id;
    }

    // Menambah Kartu Baru ke Dalam Dek (Dipakai di AddCardActivity)
    public boolean tambahKartu(String pertanyaan, String jawaban, int idDek) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_PERTANYAAN, pertanyaan);
        values.put(KEY_JAWABAN, jawaban);
        values.put(KEY_ID_DEK, idDek);
        values.put(KEY_STATUS, 0);
        long hasil = db.insert(TABLE_KARTU, null, values);
        return hasil != -1;
    }

    // Mengambil Seluruh Nama Dek secara Unik (Dipakai di MainActivity)
    public List<String> ambilSemuaDek() {
        List<String> daftarDek = new ArrayList<>();
        String selectQuery = "SELECT " + KEY_DEK_NAMA + " FROM " + TABLE_DEK;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                daftarDek.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return daftarDek;
    }

    // Menghitung Jumlah Kartu di Dalam Dek Tertentu (Dipakai di MainActivity)
    public int hitungKartuPerNamaDek(String namaDek) {
        SQLiteDatabase db = this.getReadableDatabase();
        int idDek = ambilIdDekBerdasarkanNama(namaDek);

        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_KARTU + " WHERE " + KEY_ID_DEK + " = ?", new String[]{String.valueOf(idDek)});
        int jumlah = 0;
        if (cursor.moveToFirst()) {
            jumlah = cursor.getInt(0);
        }
        cursor.close();
        return jumlah;
    }

    // Menghitung Total Seluruh Kartu di Aplikasi (Dipakai di MainActivity)
    public int hitungTotalKartu() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_KARTU, null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    // Fungsi hitung dinamis kartu yang berstatus paham (status = 1)
    public int hitungKartuDikuasai() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_KARTU + " WHERE " + KEY_STATUS + " = 1", null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    // Fungsi untuk mengubah status kartu dari FlashcardActivity
    public boolean updateStatusKartu(String pertanyaan, int status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_STATUS, status);
        int hasil = db.update(TABLE_KARTU, values, KEY_PERTANYAAN + " = ?", new String[]{pertanyaan});
        return hasil > 0;
    }

    // Menghapus Dek Beserta Seluruh Isinya Secara Bersamaan (Dipakai di MainActivity)
    public boolean hapusDekManual(String namaDek) {
        SQLiteDatabase db = this.getWritableDatabase();
        int idDek = ambilIdDekBerdasarkanNama(namaDek);
        if (idDek == -1) return false;

        db.delete(TABLE_KARTU, KEY_ID_DEK + " = ?", new String[]{String.valueOf(idDek)});
        int hasil = db.delete(TABLE_DEK, KEY_DEK_ID + " = ?", new String[]{String.valueOf(idDek)});
        return hasil > 0;
    }

    // MENYEDIAKAN FUNGSI LIST UNTUK FLASHCARD_ACTIVITY
    public List<String[]> ambilKartuPerNamaDek(String namaDek) {
        List<String[]> daftarKartu = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        int idDek = ambilIdDekBerdasarkanNama(namaDek);

        Cursor cursor = db.rawQuery("SELECT " + KEY_PERTANYAAN + ", " + KEY_JAWABAN + " FROM " + TABLE_KARTU + " WHERE " + KEY_ID_DEK + " = ?",
                new String[]{String.valueOf(idDek)});

        if (cursor.moveToFirst()) {
            do {
                String[] kartu = new String[2];
                kartu[0] = cursor.getString(0);
                kartu[1] = cursor.getString(1);
                daftarKartu.add(kartu);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return daftarKartu;
    }
}