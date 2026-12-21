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
import labtrack.model.Alat;


public class AlatDaoMemori implements AlatDao {

    private final Map<Integer, Alat> data = new LinkedHashMap<>();

    @Override
    public void simpan(Alat alat) {
        data.put(alat.getIdAlat(), alat);
    }

    @Override
    public Optional<Alat> cariById(int idAlat) {
        return Optional.ofNullable(data.get(idAlat));
    }

    @Override
    public List<Alat> semua() {
        return new ArrayList<>(data.values());
    }

    @Override
    public void perbarui(Alat alat) {
        data.put(alat.getIdAlat(), alat);
    }

    @Override
    public void hapus(int idAlat) {
        data.remove(idAlat);
    }
}

