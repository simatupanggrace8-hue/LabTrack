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
import labtrack.model.Mahasiswa;

public interface MahasiswaDao {

    void simpan(Mahasiswa mahasiswa);

    Optional<Mahasiswa> cariByNim(String nim);

    List<Mahasiswa> semua();

    void hapus(String nim);
}
