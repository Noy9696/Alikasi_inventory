package com.example.inventory;

public class KategoriModel {
    int id;
    String nama_kategori, deskripsi, created_at;

    public KategoriModel(int id, String nama_kategori, String deskripsi, String created_at) {
        this.id = id;
        this.nama_kategori = nama_kategori;
        this.deskripsi = deskripsi;
        this.created_at = created_at;
    }

    public int getId() { return id; }
    public String getNamaKategori() { return nama_kategori; }
    public String getDeskripsi() { return deskripsi; }
    public String getCreatedAt() { return created_at; }
}
