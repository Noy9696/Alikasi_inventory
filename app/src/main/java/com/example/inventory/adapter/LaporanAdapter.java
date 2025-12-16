package com.example.inventory.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.inventory.R;
import com.example.inventory.model.TransaksiModel;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class LaporanAdapter extends RecyclerView.Adapter<LaporanAdapter.ViewHolder> {

    private List<TransaksiModel> transaksiList;

    public LaporanAdapter(List<TransaksiModel> transaksiList) {
        this.transaksiList = transaksiList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_laporan, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TransaksiModel trx = transaksiList.get(position);

        holder.tvNoTransaksi.setText(trx.getNoTransaksi());
        holder.tvTanggal.setText(trx.getTanggal());
        holder.tvMetode.setText(trx.getNamaPelanggan());
        holder.tvTotal.setText(formatRupiah(trx.getTotal()));
    }

    @Override
    public int getItemCount() {
        return transaksiList.size();
    }

    private String formatRupiah(double amount) {
        NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return rupiah.format(amount);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNoTransaksi, tvTanggal, tvMetode, tvTotal;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNoTransaksi = itemView.findViewById(R.id.tv_no_transaksi);
            tvTanggal = itemView.findViewById(R.id.tv_tanggal);
            tvMetode = itemView.findViewById(R.id.tv_metode);
            tvTotal = itemView.findViewById(R.id.tv_total);
        }
    }
}
