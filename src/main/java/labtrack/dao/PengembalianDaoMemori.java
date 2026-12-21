/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package labtrack.dao;

/**
 *
 * @author Grace
 */
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import labtrack.model.Pengembalian;

public class PengembalianDaoMemori implements PengembalianDao {

    private final Map<Integer, Pengembalian> data = new LinkedHashMap<>();
    private int idBerikutnya = 1;

    @Override
    public Pengembalian simpan(Pengembalian pengembalian) {
        Pengembalian tersimpan = pengembalian.denganId(idBerikutnya++);
        data.put(tersimpan.getIdPeminjaman(), tersimpan);
        return tersimpan;
    }

    @Override
    public Optional<Pengembalian> cariByPeminjaman(int idPeminjaman) {
        return Optional.ofNullable(data.get(idPeminjaman));
    }

    @Override
    public boolean adaByLaboran(int idLaboran) {
        return data.values().stream().anyMatch(p -> p.getIdLaboran() == idLaboran);
    }
}

