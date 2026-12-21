/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package labtrack.model;

/**
 *
 * @author Grace
 */
public class Alat {

    private final int idAlat;
    private final String namaAlat;
    private final String kategori;
    private int stok;

    public Alat(int idAlat, String namaAlat, String kategori, int stok) {
        if (idAlat <= 0) {
            throw new AturanPinjamException("ID alat harus lebih dari 0");
        }
        if (namaAlat == null || namaAlat.isBlank()) {
            throw new AturanPinjamException("Nama alat tidak boleh kosong");
        }
        if (stok < 0) {
            throw new AturanPinjamException("Stok tidak boleh negatif");
        }
        this.idAlat = idAlat;
        this.namaAlat = namaAlat.trim();
        this.kategori = kategori == null ? "" : kategori.trim();
        this.stok = stok;
    }

    public int getIdAlat() {
        return idAlat;
    }

    public String getNamaAlat() {
        return namaAlat;
    }

    public String getKategori() {
        return kategori;
    }

    public int getStok() {
        return stok;
    }

    public boolean tersedia() {
        return stok > 0;
    }

    /** Mengurangi stok satu unit. Ditolak jika stok sudah habis. */
    public void kurangiStok() {
        if (stok == 0) {
            throw new AturanPinjamException("Stok alat habis: " + namaAlat);
        }
        stok--;
    }

    public void tambahStok() {
        stok++;
    }

    @Override
    public String toString() {
        return idAlat + " | " + namaAlat + " | " + kategori + " | stok: " + stok;
    }
}

