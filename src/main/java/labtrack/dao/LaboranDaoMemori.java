/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package labtrack.dao;

/**
 *
 * @author Grace
 */
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import labtrack.model.Laboran;

public class LaboranDaoMemori implements LaboranDao {

    private final Map<Integer, Laboran> data = new LinkedHashMap<>();

    @Override
    public void simpan(Laboran laboran) {
        data.put(laboran.getIdLaboran(), laboran);
    }

    @Override
    public Optional<Laboran> cariById(int idLaboran) {
        return Optional.ofNullable(data.get(idLaboran));
    }

    @Override
    public List<Laboran> semua() {
        return new ArrayList<>(data.values());
    }

    @Override
    public void hapus(int idLaboran) {
        data.remove(idLaboran);
    }
}
