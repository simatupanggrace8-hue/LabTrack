/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package labtrack.model;

/**
 *
 * @author Grace
 */
import java.time.LocalDate;

public class Peminjaman {

    private final int idPeminjaman;
    private final int idAlat;
    private final int idLaboran;
    private final String nim;
    private final LocalDate tanggalPinjam;

    /** idPeminjaman bernilai 0 selama belum disimpan; DAO yang memberi ID. */
    public Peminjaman(int idPeminjaman, int idAlat, int idLaboran, String nim, LocalDate tanggalPinjam) {
        if (tanggalPinjam == null) {
            throw new AturanPinjamException("Tanggal pinjam wajib diisi");
        }
        this.idPeminjaman = idPeminjaman;
        this.idAlat = idAlat;
        this.idLaboran = idLaboran;
        this.nim = nim;
        this.tanggalPinjam = tanggalPinjam;
    }

    public Peminjaman denganId(int idBaru) {
        return new Peminjaman(idBaru, idAlat, idLaboran, nim, tanggalPinjam);
    }

    public int getIdPeminjaman() {
        return idPeminjaman;
    }

    public int getIdAlat() {
        return idAlat;
    }

    public int getIdLaboran() {
        return idLaboran;
    }

    public String getNim() {
        return nim;
    }

    public LocalDate getTanggalPinjam() {
        return tanggalPinjam;
    }

    @Override
    public String toString() {
        return "Pinjam #" + idPeminjaman + " | NIM " + nim + " | alat " + idAlat
                + " | laboran " + idLaboran + " | " + tanggalPinjam;
    }
}

