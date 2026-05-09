package com.example.sinilai;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Class untuk mengelola database SQLite.
 * Berisi semua operasi CRUD (Create, Read, Update, Delete) untuk tabel siswa.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Konfigurasi database
    private static final String DATABASE_NAME = "sinilai.db";
    private static final int DATABASE_VERSION = 1;

    // Nama tabel & kolom
    private static final String TABLE_SISWA = "siswa";
    private static final String COL_ID = "id";
    private static final String COL_NAMA = "nama";
    private static final String COL_NIS = "nis";
    private static final String COL_KELAS = "kelas";
    private static final String COL_MAPEL = "mapel";
    private static final String COL_NILAI = "nilai";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Dipanggil OTOMATIS saat database pertama kali dibuat.
     * Di sini kita buat tabel-nya.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_SISWA + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAMA + " TEXT NOT NULL, " +
                COL_NIS + " TEXT NOT NULL, " +
                COL_KELAS + " TEXT NOT NULL, " +
                COL_MAPEL + " TEXT NOT NULL, " +
                COL_NILAI + " INTEGER NOT NULL)";
        db.execSQL(createTable);
    }

    /**
     * Dipanggil saat versi database di-upgrade.
     * Strategi sederhana: drop tabel lama, buat ulang.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SISWA);
        onCreate(db);
    }

    // ============== CREATE ==============
    public long insertSiswa(@NonNull Siswa siswa) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAMA, siswa.getNama());
        values.put(COL_NIS, siswa.getNis());
        values.put(COL_KELAS, siswa.getKelas());
        values.put(COL_MAPEL, siswa.getMapel());
        values.put(COL_NILAI, siswa.getNilai());

        long id = db.insert(TABLE_SISWA, null, values);
        db.close();
        return id; // -1 jika gagal, ID baru jika sukses
    }

    // ============== READ ALL ==============
    public List<Siswa> getAllSiswa() {
        List<Siswa> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // SELECT * FROM siswa ORDER BY nama ASC
        Cursor cursor = db.query(TABLE_SISWA, null, null, null,
                null, null, COL_NAMA + " ASC");

        if (cursor.moveToFirst()) {
            do {
                Siswa siswa = new Siswa(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NIS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_KELAS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_MAPEL)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_NILAI))
                );
                list.add(siswa);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // ============== UPDATE ==============
    public int updateSiswa(@NonNull Siswa siswa) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAMA, siswa.getNama());
        values.put(COL_NIS, siswa.getNis());
        values.put(COL_KELAS, siswa.getKelas());
        values.put(COL_MAPEL, siswa.getMapel());
        values.put(COL_NILAI, siswa.getNilai());

        int rows = db.update(TABLE_SISWA, values,
                COL_ID + " = ?",
                new String[]{String.valueOf(siswa.getId())});
        db.close();
        return rows; // jumlah baris yang ter-update
    }

    // ============== DELETE ==============
    public int deleteSiswa(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_SISWA,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    // ============== COUNT (bonus) ==============
    public int getCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_SISWA, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }
}
