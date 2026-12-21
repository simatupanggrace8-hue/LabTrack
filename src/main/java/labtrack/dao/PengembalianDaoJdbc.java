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
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import labtrack.model.KondisiAlat;
import labtrack.model.Pengembalian;

public class PengembalianDaoJdbc implements PengembalianDao {

    private final Koneksi koneksi;

    public PengembalianDaoJdbc(Koneksi koneksi) {
        this.koneksi = koneksi;
    }

    @Override
    public Pengembalian simpan(Pengembalian p) {
        String sql = "INSERT INTO pengembalian (id_peminjaman, id_laboran, tanggal_kembali, kondisi_alat) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getIdPeminjaman());
            ps.setInt(2, p.getIdLaboran());
            ps.setDate(3, Date.valueOf(p.getTanggalKembali()));
            ps.setString(4, p.getKondisiAlat().getLabel());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                kunci.next();
                return p.denganId(kunci.getInt("id_pengembalian"));
            }
        } catch (SQLException e) {
            throw new DaoException("Gagal menyimpan pengembalian: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Pengembalian> cariByPeminjaman(int idPeminjaman) {
        String sql = "SELECT id_pengembalian, id_peminjaman, id_laboran, tanggal_kembali, kondisi_alat "
                + "FROM pengembalian WHERE id_peminjaman = ?";
        try (Connection c = koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idPeminjaman);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Pengembalian(rs.getInt("id_pengembalian"),
                        rs.getInt("id_peminjaman"), rs.getInt("id_laboran"),
                        rs.getDate("tanggal_kembali").toLocalDate(),
                        KondisiAlat.dariLabel(rs.getString("kondisi_alat"))));
            }
        } catch (SQLException e) {
            throw new DaoException("Gagal mencari pengembalian: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean adaByLaboran(int idLaboran) {
        String sql = "SELECT 1 FROM pengembalian WHERE id_laboran = ? LIMIT 1";
        try (Connection c = koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idLaboran);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DaoException("Gagal memeriksa pengembalian: " + e.getMessage(), e);
        }
    }
}

