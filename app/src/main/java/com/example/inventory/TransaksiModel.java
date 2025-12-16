package com.example.inventory;

public class TransaksiModel {
    private int id;
    private String noTransaksi;
    private String tanggal;
    private double total;
    private String status;
    private String metodePembayaran;

    public TransaksiModel(int id, String noTransaksi, String tanggal, double total, String status, String metodePembayaran) {
        this.id = id;
        this.noTransaksi = noTransaksi;
        this.tanggal = tanggal;
        this.total = total;
        this.status = status;
        this.metodePembayaran = metodePembayaran;
    }

    public int getId() { return id; }
    public String getNoTransaksi() { return noTransaksi; }
    public String getTanggal() { return tanggal; }
    public double getTotal() { return total; }
    public String getStatus() { return status; }
    public String getMetodePembayaran() { return metodePembayaran; }
}
