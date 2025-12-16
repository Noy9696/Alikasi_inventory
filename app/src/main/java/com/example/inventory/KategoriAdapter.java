package com.example.inventory;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class KategoriAdapter extends RecyclerView.Adapter<KategoriAdapter.ViewHolder> {
    private final List<KategoriModel> kategoriList;

    public KategoriAdapter(List<KategoriModel> kategoriList) {
        this.kategoriList = kategoriList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_kategori, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        KategoriModel kategori = kategoriList.get(position);
        holder.tvNama.setText(kategori.getNamaKategori());
        holder.tvDeskripsi.setText(kategori.getDeskripsi());
    }

    @Override
    public int getItemCount() {
        return kategoriList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNama, tvDeskripsi;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNama = itemView.findViewById(R.id.tv_nama_kategori);
            tvDeskripsi = itemView.findViewById(R.id.tv_deskripsi);
        }
    }
}
