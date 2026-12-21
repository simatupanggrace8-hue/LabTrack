/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package labtrack.dao;

/**
 *
 * @author Grace
 */
import java.util.List;
import java.util.Optional;
import labtrack.model.Laboran;

public interface LaboranDao {

    void simpan(Laboran laboran);

    Optional<Laboran> cariById(int idLaboran);

    List<Laboran> semua();

    void hapus(int idLaboran);
}

