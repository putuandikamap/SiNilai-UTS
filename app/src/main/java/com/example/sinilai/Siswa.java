package com.example.sinilai;

/**
 * Model class untuk merepresentasikan data Siswa.
 * Berisi properti nama, NIS, kelas, mata pelajaran, dan nilai.
 */
public class Siswa {
    private int id;
    private String nama;
    private String nis;
    private String kelas;
    private String mapel;
    private int nilai;

    // Constructor kosong (diperlukan untuk beberapa kasus)
    public Siswa() {
    }

    // Constructor lengkap (untuk data yang sudah ada di database, punya ID)
    public Siswa(int id, String nama, String nis, String kelas, String mapel, int nilai) {
        this.id = id;
        this.nama = nama;
        this.nis = nis;
        this.kelas = kelas;
        this.mapel = mapel;
        this.nilai = nilai;
    }

    // Constructor untuk data baru (belum punya ID, akan di-generate SQLite)
    public Siswa(String nama, String nis, String kelas, String mapel, int nilai) {
        this.nama = nama;
        this.nis = nis;
        this.kelas = kelas;
        this.mapel = mapel;
        this.nilai = nilai;
    }

    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getNis() { return nis; }
    public void setNis(String nis) { this.nis = nis; }

    public String getKelas() { return kelas; }
    public void setKelas(String kelas) { this.kelas = kelas; }

    public String getMapel() { return mapel; }
    public void setMapel(String mapel) { this.mapel = mapel; }

    public int getNilai() { return nilai; }
    public void setNilai(int nilai) { this.nilai = nilai; }

    /**
     * Mengambil 2 huruf inisial dari nama (contoh: "Ayu Wulandari" -> "AW")
     * Dipakai untuk avatar lingkaran di item list.
     */
    public String getInisial() {
        if (nama == null || nama.trim().isEmpty()) return "?";
        String[] parts = nama.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
    }
}
