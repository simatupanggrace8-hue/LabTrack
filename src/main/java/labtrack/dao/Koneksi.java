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
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {

    private final String url;
    private final String user;
    private final String password;

    public Koneksi(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static Koneksi dariLingkungan(String awalan, String urlBawaan) {
        return new Koneksi(
                ambil(awalan + "_DB_URL", urlBawaan),
                ambil(awalan + "_DB_USER", "postgres"),
                ambil(awalan + "_DB_PASSWORD", "postgres"));
    }

    private static String ambil(String nama, String bawaan) {
        String nilai = System.getenv(nama);
        return (nilai == null || nilai.isBlank()) ? bawaan : nilai;
    }

    public Connection buka() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public void uji() {
        try (Connection c = buka()) {
            if (!c.isValid(3)) {
                throw new DaoException("Koneksi tidak valid", null);
            }
        } catch (SQLException e) {
            throw new DaoException("Koneksi gagal: " + e.getMessage(), e);
        }
    }

    public String getUrl() {
        return url;
    }
}