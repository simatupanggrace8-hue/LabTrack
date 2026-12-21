/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package labtrack.model;

/**
 *
 * @author Grace
 */
public class Mahasiswa {

    private final String nim;
    private final String nama;
    private final String prodi;
    private final String noTelepon;

    public Mahasiswa(String nim, String nama, String prodi, String noTelepon) {
        if (nim == null || nim.isBlank()) {
            throw new AturanPinjamException("NIM tidak boleh kosong");
        }
        if (nama == null || nama.isBlank()) {
            throw new AturanPinjamException("Nama tidak boleh kosong");
        }
        this.nim = nim.trim();
        this.nama = nama.trim();
        this.prodi = prodi == null ? "" : prodi.trim();
        this.noTelepon = noTelepon == null ? "" : noTelepon.trim();
    }

    public String getNim() {
        return nim;
    }

    public String getNama() {
        return nama;
    }

    public String getProdi() {
        return prodi;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    @Override
    public String toString() {
        return nim + " | " + nama + " | " + prodi + " | " + noTelepon;
    }
}
