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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import labtrack.model.Peminjaman;

public class PeminjamanDaoJdbc implements PeminjamanDao {

    private static final String KOLOM = "id_peminjaman, id_alat, id_laboran, nim, tanggal_pinjam";

    private final Koneksi koneksi;

    public PeminjamanDaoJdbc(Koneksi koneksi) {
        this.koneksi = koneksi;
    }

    @Override
    public Peminjaman simpan(Peminjaman p) {
        String sql = "INSERT INTO peminjaman (id_alat, id_laboran, nim, tanggal_pinjam) VALUES (?, ?, ?, ?)";
        try (Connection c = koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getIdAlat());
            ps.setInt(2, p.getIdLaboran());
            ps.setString(3, p.getNim());
            ps.setDate(4, Date.valueOf(p.getTanggalPinjam()));
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                kunci.next();
                return p.denganId(kunci.getInt("id_peminjaman"));
            }
        } catch (SQLException e) {
            throw new DaoException("Gagal menyimpan peminjaman: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(int idPeminjaman) {
        List<Peminjaman> hasil = ambil("SELECT " + KOLOM + " FROM peminjaman WHERE id_peminjaman = ?",
                ps -> ps.setInt(1, idPeminjaman));
        return hasil.stream().findFirst();
    }

    @Override
    public List<Peminjaman> cariByNim(String nim) {
        return ambil("SELECT " + KOLOM + " FROM peminjaman WHERE nim = ? ORDER BY id_peminjaman",
                ps -> ps.setString(1, nim));
    }

    @Override
    public List<Peminjaman> semua() {
        return ambil("SELECT " + KOLOM + " FROM peminjaman ORDER BY id_peminjaman", ps -> { });
    }

    @Override
    public boolean adaByNim(String nim) {
        return !ambil("SELECT " + KOLOM + " FROM peminjaman WHERE nim = ? LIMIT 1",
                ps -> ps.setString(1, nim)).isEmpty();
    }

    @Override
    public boolean adaByAlat(int idAlat) {
        return !ambil("SELECT " + KOLOM + " FROM peminjaman WHERE id_alat = ? LIMIT 1",
                ps -> ps.setInt(1, idAlat)).isEmpty();
    }

    @Override
    public boolean adaByLaboran(int idLaboran) {
        return !ambil("SELECT " + KOLOM + " FROM peminjaman WHERE id_laboran = ? LIMIT 1",
                ps -> ps.setInt(1, idLaboran)).isEmpty();
    }

    /** Mengisi parameter pada PreparedStatement. */
    private interface PengisiParameter {
        void isi(PreparedStatement ps) throws SQLException;
    }

    private List<Peminjaman> ambil(String sql, PengisiParameter pengisi) {
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection c = koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            pengisi.isi(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Peminjaman(rs.getInt("id_peminjaman"), rs.getInt("id_alat"),
                            rs.getInt("id_laboran"), rs.getString("nim"),
                            rs.getDate("tanggal_pinjam").toLocalDate()));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DaoException("Gagal membaca peminjaman: " + e.getMessage(), e);
        }
    }
}
