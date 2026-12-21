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

public class Pengembalian {

    private final int idPengembalian;
    private final int idPeminjaman;
    private final int idLaboran;
    private final LocalDate tanggalKembali;
    private final KondisiAlat kondisiAlat;

    /** idPengembalian bernilai 0 selama belum disimpan; DAO yang memberi ID. */
    public Pengembalian(int idPengembalian, int idPeminjaman, int idLaboran,
                        LocalDate tanggalKembali, KondisiAlat kondisiAlat) {
        if (tanggalKembali == null) {
            throw new AturanPinjamException("Tanggal kembali wajib diisi");
        }
        if (kondisiAlat == null) {
            throw new AturanPinjamException("Kondisi alat wajib diisi");
        }
        this.idPengembalian = idPengembalian;
        this.idPeminjaman = idPeminjaman;
        this.idLaboran = idLaboran;
        this.tanggalKembali = tanggalKembali;
        this.kondisiAlat = kondisiAlat;
    }

    public Pengembalian denganId(int idBaru) {
        return new Pengembalian(idBaru, idPeminjaman, idLaboran, tanggalKembali, kondisiAlat);
    }

    public int getIdPengembalian() {
        return idPengembalian;
    }

    public int getIdPeminjaman() {
        return idPeminjaman;
    }

    public int getIdLaboran() {
        return idLaboran;
    }

    public LocalDate getTanggalKembali() {
        return tanggalKembali;
    }

    public KondisiAlat getKondisiAlat() {
        return kondisiAlat;
    }

    @Override
    public String toString() {
        return "Kembali #" + idPengembalian + " | pinjam #" + idPeminjaman + " | laboran " + idLaboran
                + " | " + tanggalKembali + " | " + kondisiAlat.getLabel();
    }
}

