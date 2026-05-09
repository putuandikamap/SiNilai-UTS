package com.example.sinilai;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter untuk RecyclerView.
 * Tugasnya: menjembatani data List<Siswa> dengan tampilan list (item_siswa.xml).
 */
public class SiswaAdapter extends RecyclerView.Adapter<SiswaAdapter.ViewHolder> {

    private final Context context;
    private List<Siswa> list;
    private final OnItemClickListener listener;

    /**
     * Interface callback untuk menangani klik item dan klik tombol hapus.
     * MainActivity yang akan implementasi method ini.
     */
    public interface OnItemClickListener {
        void onItemClick(Siswa siswa);    // klik kartu -> edit
        void onDeleteClick(Siswa siswa);  // klik ikon hapus
    }

    public SiswaAdapter(Context context, List<Siswa> list, OnItemClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    /**
     * Method untuk refresh data list dari luar.
     */
    public void updateList(List<Siswa> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    /**
     * Membuat ViewHolder baru (mem-inflate layout item_siswa.xml).
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_siswa, parent, false);
        return new ViewHolder(view);
    }

    /**
     * Mengisi data ke setiap baris list.
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Siswa siswa = list.get(position);

        holder.tvInisial.setText(siswa.getInisial());
        holder.tvNama.setText(siswa.getNama());
        holder.tvDetail.setText(String.format("NIS %s · %s", siswa.getNis(), siswa.getMapel()));
        holder.tvKelas.setText(String.format("Kelas %s", siswa.getKelas()));
        holder.tvNilai.setText(String.valueOf(siswa.getNilai()));

        // Klik kartu -> buka mode edit
        holder.itemView.setOnClickListener(v -> listener.onItemClick(siswa));

        // Klik ikon hapus -> tampil dialog konfirmasi
        holder.btnHapus.setOnClickListener(v -> listener.onDeleteClick(siswa));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    /**
     * ViewHolder = wadah untuk view tiap baris (biar tidak findViewById berulang-ulang).
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvInisial, tvNama, tvDetail, tvKelas, tvNilai;
        ImageView btnHapus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInisial = itemView.findViewById(R.id.tv_inisial);
            tvNama = itemView.findViewById(R.id.tv_nama);
            tvDetail = itemView.findViewById(R.id.tv_detail);
            tvKelas = itemView.findViewById(R.id.tv_kelas);
            tvNilai = itemView.findViewById(R.id.tv_nilai);
            btnHapus = itemView.findViewById(R.id.btn_hapus);
        }
    }
}
