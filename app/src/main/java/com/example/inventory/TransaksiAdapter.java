package com.example.inventory;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TransaksiAdapter extends RecyclerView.Adapter<TransaksiAdapter.ViewHolder> {

    private List<TransaksiModel> transaksiList;

    public TransaksiAdapter(List<TransaksiModel> transaksiList) {
        this.transaksiList = transaksiList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaksi, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TransaksiModel transaksi = transaksiList.get(position);
        holder.tvNoTransaksi.setText(transaksi.getNoTransaksi());
        holder.tvTanggal.setText(transaksi.getTanggal());
        holder.tvTotal.setText("Rp " + transaksi.getTotal());
        holder.tvStatus.setText(transaksi.getStatus());
        holder.tvMetode.setText(transaksi.getMetodePembayaran());
    }

    @Override
    public int getItemCount() {
        return transaksiList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNoTransaksi, tvTanggal, tvTotal, tvStatus, tvMetode;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNoTransaksi = itemView.findViewById(R.id.tv_no_transaksi);
            tvTanggal = itemView.findViewById(R.id.tv_tanggal);
            tvTotal = itemView.findViewById(R.id.tv_total);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvMetode = itemView.findViewById(R.id.tv_metode);
        }
    }
}
