/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package labtrack.dao;

/**
 *
 * @author Grace
 */
import java.util.Optional;
import labtrack.model.Pengembalian;

public interface PengembalianDao {

    /** Menyimpan pengembalian baru dan mengembalikannya lengkap dengan ID dari penyimpanan. */
    Pengembalian simpan(Pengembalian pengembalian);

    Optional<Pengembalian> cariByPeminjaman(int idPeminjaman);

    boolean adaByLaboran(int idLaboran);
}
