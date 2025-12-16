package com.example.inventory.model;

public class TransaksiModel {
    private String noTransaksi;
    private String tanggal;
    private String namaPelanggan;
    private double total;

    public TransaksiModel(String noTransaksi, String tanggal, String namaPelanggan, double total) {
        this.noTransaksi = noTransaksi;
        this.tanggal = tanggal;
        this.namaPelanggan = namaPelanggan;
        this.total = total;
    }

    public String getNoTransaksi() {
        return noTransaksi;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public double getTotal() {
        return total;
    }
}
