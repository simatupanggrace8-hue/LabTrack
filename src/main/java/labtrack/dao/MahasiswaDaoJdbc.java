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
import labtrack.model.Mahasiswa;

public class MahasiswaDaoJdbc implements MahasiswaDao {

    private final Koneksi koneksi;

    public MahasiswaDaoJdbc(Koneksi koneksi) {
        this.koneksi = koneksi;
    }

    @Override
    public void simpan(Mahasiswa m) {
        String sql = "INSERT INTO mahasiswa (nim, nama, prodi, no_telepon) VALUES (?, ?, ?, ?)";
        try (Connection c = koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNim());
            ps.setString(2, m.getNama());
            ps.setString(3, m.getProdi());
            ps.setString(4, m.getNoTelepon());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Gagal menyimpan mahasiswa: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Mahasiswa> cariByNim(String nim) {
        String sql = "SELECT nim, nama, prodi, no_telepon FROM mahasiswa WHERE nim = ?";
        try (Connection c = koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(baca(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Gagal mencari mahasiswa: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Mahasiswa> semua() {
        String sql = "SELECT nim, nama, prodi, no_telepon FROM mahasiswa ORDER BY nim";
        List<Mahasiswa> hasil = new ArrayList<>();
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(baca(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal membaca daftar mahasiswa: " + e.getMessage(), e);
        }
    }

    @Override
    public void hapus(String nim) {
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM mahasiswa WHERE nim = ?")) {
            ps.setString(1, nim);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Gagal menghapus mahasiswa: " + e.getMessage(), e);
        }
    }

    private Mahasiswa baca(ResultSet rs) throws SQLException {
        return new Mahasiswa(rs.getString("nim"), rs.getString("nama"),
                rs.getString("prodi"), rs.getString("no_telepon"));
    }
}
