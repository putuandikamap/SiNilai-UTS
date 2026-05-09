package com.example.sinilai;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Objects;

/**
 * Activity untuk Tambah & Edit data siswa.
 * Mode Tambah: dipanggil tanpa extras
 * Mode Edit: dipanggil dengan extras "ID", "NAMA", "NIS", dst.
 */
public class FormActivity extends AppCompatActivity {

    private TextInputEditText etNama, etNis, etKelas, etMapel, etNilai;
    private MaterialButton btnSimpan;
    private DatabaseHelper db;

    private int id = -1;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        // Setup toolbar dengan tombol back
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // Inisialisasi database & view
        db = new DatabaseHelper(this);
        etNama = findViewById(R.id.et_nama);
        etNis = findViewById(R.id.et_nis);
        etKelas = findViewById(R.id.et_kelas);
        etMapel = findViewById(R.id.et_mapel);
        etNilai = findViewById(R.id.et_nilai);
        btnSimpan = findViewById(R.id.btn_simpan);

        // Cek apakah Activity ini dipanggil untuk edit (ada extra "ID")
        if (getIntent().hasExtra("ID")) {
            isEditMode = true;
            id = getIntent().getIntExtra("ID", -1);
            etNama.setText(getIntent().getStringExtra("NAMA"));
            etNis.setText(getIntent().getStringExtra("NIS"));
            etKelas.setText(getIntent().getStringExtra("KELAS"));
            etMapel.setText(getIntent().getStringExtra("MAPEL"));
            etNilai.setText(String.valueOf(getIntent().getIntExtra("NILAI", 0)));
            Objects.requireNonNull(getSupportActionBar()).setTitle(R.string.title_edit);
            btnSimpan.setText(R.string.btn_perbarui);
        } else {
            Objects.requireNonNull(getSupportActionBar()).setTitle(R.string.title_tambah);
        }

        // Tombol simpan
        btnSimpan.setOnClickListener(v -> simpanData());
    }

    /**
     * Validasi input + simpan ke database.
     */
    private void simpanData() {
        String nama = etNama.getText() != null ? etNama.getText().toString().trim() : "";
        String nis = etNis.getText() != null ? etNis.getText().toString().trim() : "";
        String kelas = etKelas.getText() != null ? etKelas.getText().toString().trim() : "";
        String mapel = etMapel.getText() != null ? etMapel.getText().toString().trim() : "";
        String nilaiStr = etNilai.getText() != null ? etNilai.getText().toString().trim() : "";

        // ===== VALIDASI input wajib =====
        if (TextUtils.isEmpty(nama)) { etNama.setError("Nama harus diisi"); etNama.requestFocus(); return; }
        if (TextUtils.isEmpty(nis))  { etNis.setError("NIS harus diisi"); etNis.requestFocus(); return; }
        if (TextUtils.isEmpty(kelas)){ etKelas.setError("Kelas harus diisi"); etKelas.requestFocus(); return; }
        if (TextUtils.isEmpty(mapel)){ etMapel.setError("Mata pelajaran harus diisi"); etMapel.requestFocus(); return; }
        if (TextUtils.isEmpty(nilaiStr)){ etNilai.setError("Nilai harus diisi"); etNilai.requestFocus(); return; }

        // ===== VALIDASI nilai harus angka 0-100 =====
        int nilai;
        try {
            nilai = Integer.parseInt(nilaiStr);
        } catch (NumberFormatException e) {
            etNilai.setError("Nilai harus berupa angka");
            etNilai.requestFocus();
            return;
        }
        if (nilai < 0 || nilai > 100) {
            etNilai.setError("Nilai harus antara 0 sampai 100");
            etNilai.requestFocus();
            return;
        }

        // ===== Simpan / Update ke SQLite =====
        if (isEditMode) {
            Siswa siswa = new Siswa(id, nama, nis, kelas, mapel, nilai);
            int rows = db.updateSiswa(siswa);
            if (rows > 0) {
                Toast.makeText(this, "Data berhasil diperbarui", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Gagal memperbarui data", Toast.LENGTH_SHORT).show();
            }
        } else {
            Siswa siswa = new Siswa(nama, nis, kelas, mapel, nilai);
            long resultId = db.insertSiswa(siswa);
            if (resultId != -1) {
                Toast.makeText(this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Gagal menyimpan data", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
