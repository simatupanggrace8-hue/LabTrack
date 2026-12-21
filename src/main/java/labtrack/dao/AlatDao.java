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
import labtrack.model.Alat;

public interface AlatDao {

    void simpan(Alat alat);

    Optional<Alat> cariById(int idAlat);

    List<Alat> semua();

    /** Memperbarui stok alat. */
    void perbarui(Alat alat);

    void hapus(int idAlat);
}

