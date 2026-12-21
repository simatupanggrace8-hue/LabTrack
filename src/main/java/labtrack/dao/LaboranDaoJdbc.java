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
import labtrack.model.Laboran;

public class LaboranDaoJdbc implements LaboranDao {

    private final Koneksi koneksi;

    public LaboranDaoJdbc(Koneksi koneksi) {
        this.koneksi = koneksi;
    }

    @Override
    public void simpan(Laboran l) {
        String sql = "INSERT INTO laboran (id_laboran, nama_laboran, no_telepon, email) VALUES (?, ?, ?, ?)";
        try (Connection c = koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, l.getIdLaboran());
            ps.setString(2, l.getNamaLaboran());
            ps.setString(3, l.getNoTelepon());
            ps.setString(4, l.getEmail());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Gagal menyimpan laboran: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Laboran> cariById(int idLaboran) {
        String sql = "SELECT id_laboran, nama_laboran, no_telepon, email FROM laboran WHERE id_laboran = ?";
        try (Connection c = koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idLaboran);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(baca(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Gagal mencari laboran: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Laboran> semua() {
        String sql = "SELECT id_laboran, nama_laboran, no_telepon, email FROM laboran ORDER BY id_laboran";
        List<Laboran> hasil = new ArrayList<>();
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(baca(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal membaca daftar laboran: " + e.getMessage(), e);
        }
    }

    @Override
    public void hapus(int idLaboran) {
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM laboran WHERE id_laboran = ?")) {
            ps.setInt(1, idLaboran);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Gagal menghapus laboran: " + e.getMessage(), e);
        }
    }

    private Laboran baca(ResultSet rs) throws SQLException {
        return new Laboran(rs.getInt("id_laboran"), rs.getString("nama_laboran"),
                rs.getString("no_telepon"), rs.getString("email"));
    }
}
