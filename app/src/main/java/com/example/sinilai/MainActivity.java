package com.example.sinilai;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Halaman utama: menampilkan daftar siswa dalam RecyclerView.
 * Klik FAB (+) -> buka form tambah.
 * Klik kartu -> buka form edit.
 * Klik ikon trash -> dialog konfirmasi hapus.
 */
public class MainActivity extends AppCompatActivity implements SiswaAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private SiswaAdapter adapter;
    private DatabaseHelper db;
    private View emptyView;
    private TextView tvCount;
    private List<Siswa> siswaList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Inisialisasi database & view
        db = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recycler_view);
        emptyView = findViewById(R.id.empty_view);
        tvCount = findViewById(R.id.tv_count);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SiswaAdapter(this, siswaList, this);
        recyclerView.setAdapter(adapter);

        // FAB (Floating Action Button) - tombol tambah
        FloatingActionButton fab = findViewById(R.id.fab_tambah);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FormActivity.class);
            startActivity(intent);
        });
    }

    /**
     * onResume dipanggil setiap kali activity ini muncul ke depan,
     * termasuk saat kembali dari FormActivity. Ini cara kita refresh data.
     */
    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        siswaList = db.getAllSiswa();
        adapter.updateList(siswaList);

        // Update counter total
        tvCount.setText(String.format("%d siswa terdaftar", siswaList.size()));

        // Tampilkan empty state jika data kosong
        if (siswaList.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Callback dari adapter saat item di-klik (mode edit).
     * Kirim semua data via Intent extras ke FormActivity.
     */
    @Override
    public void onItemClick(Siswa siswa) {
        Intent intent = new Intent(MainActivity.this, FormActivity.class);
        intent.putExtra("ID", siswa.getId());
        intent.putExtra("NAMA", siswa.getNama());
        intent.putExtra("NIS", siswa.getNis());
        intent.putExtra("KELAS", siswa.getKelas());
        intent.putExtra("MAPEL", siswa.getMapel());
        intent.putExtra("NILAI", siswa.getNilai());
        startActivity(intent);
    }

    /**
     * Callback dari adapter saat tombol hapus diklik.
     * Tampilkan dialog konfirmasi sebelum benar-benar menghapus.
     */
    @Override
    public void onDeleteClick(Siswa siswa) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Data")
                .setMessage("Yakin ingin menghapus data " + siswa.getNama() + "?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    int rows = db.deleteSiswa(siswa.getId());
                    if (rows > 0) {
                        Toast.makeText(this, "Data berhasil dihapus", Toast.LENGTH_SHORT).show();
                        loadData();
                    } else {
                        Toast.makeText(this, "Gagal menghapus data", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
