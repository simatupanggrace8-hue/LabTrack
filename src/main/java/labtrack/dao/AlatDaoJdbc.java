/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package labtrack.dao;

/**
 *
 * @author Grace
 */
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import labtrack.model.Alat;

public class AlatDaoJdbc implements AlatDao {

    private final Koneksi koneksi;

    public AlatDaoJdbc(Koneksi koneksi) {
        this.koneksi = koneksi;
    }

    @Override
    public void simpan(Alat a) {
        String sql = "INSERT INTO alat (id_alat, nama_alat, kategori, stok) VALUES (?, ?, ?, ?)";
        try (Connection c = koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, a.getIdAlat());
            ps.setString(2, a.getNamaAlat());
            ps.setString(3, a.getKategori());
            ps.setInt(4, a.getStok());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Gagal menyimpan alat: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Alat> cariById(int idAlat) {
        String sql = "SELECT id_alat, nama_alat, kategori, stok FROM alat WHERE id_alat = ?";
        try (Connection c = koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idAlat);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(baca(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Gagal mencari alat: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Alat> semua() {
        String sql = "SELECT id_alat, nama_alat, kategori, stok FROM alat ORDER BY id_alat";
        List<Alat> hasil = new ArrayList<>();
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(baca(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal membaca daftar alat: " + e.getMessage(), e);
        }
    }

    @Override
    public void perbarui(Alat a) {
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement("UPDATE alat SET stok = ? WHERE id_alat = ?")) {
            ps.setInt(1, a.getStok());
            ps.setInt(2, a.getIdAlat());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Gagal memperbarui stok alat: " + e.getMessage(), e);
        }
    }

    @Override
    public void hapus(int idAlat) {
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM alat WHERE id_alat = ?")) {
            ps.setInt(1, idAlat);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Gagal menghapus alat: " + e.getMessage(), e);
        }
    }

    private Alat baca(ResultSet rs) throws SQLException {
        return new Alat(rs.getInt("id_alat"), rs.getString("nama_alat"),
                rs.getString("kategori"), rs.getInt("stok"));
    }
}
