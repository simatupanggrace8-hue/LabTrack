/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package labtrack.dao;

/**
 *
 * @author Grace
 */
import java.util.List;
import java.util.Optional;
import labtrack.model.Peminjaman;

public interface PeminjamanDao {

    /** Menyimpan peminjaman baru dan mengembalikannya lengkap dengan ID dari penyimpanan. */
    Peminjaman simpan(Peminjaman peminjaman);

    Optional<Peminjaman> cariById(int idPeminjaman);

    List<Peminjaman> cariByNim(String nim);

    List<Peminjaman> semua();

    boolean adaByNim(String nim);

    boolean adaByAlat(int idAlat);

    boolean adaByLaboran(int idLaboran);
}
