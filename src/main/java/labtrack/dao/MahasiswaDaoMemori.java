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
import labtrack.model.Mahasiswa;

/** Implementasi DAO di memori, dipakai untuk test tanpa database. */
public class MahasiswaDaoMemori implements MahasiswaDao {

    private final Map<String, Mahasiswa> data = new LinkedHashMap<>();

    @Override
    public void simpan(Mahasiswa mahasiswa) {
        data.put(mahasiswa.getNim(), mahasiswa);
    }

    @Override
    public Optional<Mahasiswa> cariByNim(String nim) {
        return Optional.ofNullable(data.get(nim));
    }

    @Override
    public List<Mahasiswa> semua() {
        return new ArrayList<>(data.values());
    }

    @Override
    public void hapus(String nim) {
        data.remove(nim);
    }
}
