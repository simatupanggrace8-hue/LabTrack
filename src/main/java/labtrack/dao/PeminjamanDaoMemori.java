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
import labtrack.model.Peminjaman;

/** Implementasi DAO di memori, dipakai untuk test tanpa database. */
public class PeminjamanDaoMemori implements PeminjamanDao {

    private final Map<Integer, Peminjaman> data = new LinkedHashMap<>();
    private int idBerikutnya = 1;

    @Override
    public Peminjaman simpan(Peminjaman peminjaman) {
        Peminjaman tersimpan = peminjaman.denganId(idBerikutnya++);
        data.put(tersimpan.getIdPeminjaman(), tersimpan);
        return tersimpan;
    }

    @Override
    public Optional<Peminjaman> cariById(int idPeminjaman) {
        return Optional.ofNullable(data.get(idPeminjaman));
    }

    @Override
    public List<Peminjaman> cariByNim(String nim) {
        List<Peminjaman> hasil = new ArrayList<>();
        for (Peminjaman p : data.values()) {
            if (p.getNim().equals(nim)) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    @Override
    public List<Peminjaman> semua() {
        return new ArrayList<>(data.values());
    }

    @Override
    public boolean adaByNim(String nim) {
        return data.values().stream().anyMatch(p -> p.getNim().equals(nim));
    }

    @Override
    public boolean adaByAlat(int idAlat) {
        return data.values().stream().anyMatch(p -> p.getIdAlat() == idAlat);
    }

    @Override
    public boolean adaByLaboran(int idLaboran) {
        return data.values().stream().anyMatch(p -> p.getIdLaboran() == idLaboran);
    }
}
