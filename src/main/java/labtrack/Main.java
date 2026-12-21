/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package labtrack;

/**
 *
 * @author Grace
 */
import java.time.Clock;
import labtrack.controller.LabController;
import labtrack.dao.AlatDaoJdbc;
import labtrack.dao.DaoException;
import labtrack.dao.Koneksi;
import labtrack.dao.LaboranDaoJdbc;
import labtrack.dao.MahasiswaDaoJdbc;
import labtrack.dao.PeminjamanDaoJdbc;
import labtrack.dao.PengembalianDaoJdbc;
import labtrack.model.PeminjamanService;
import labtrack.view.KonsolView;
import labtrack.view.LabView;

public class Main {

    public static void main(String[] args) {
        LabView view = new KonsolView();
        Koneksi koneksi = Koneksi.dariLingkungan("LABTRACK", "jdbc:postgresql://localhost:5432/labtrack");

        try {
            koneksi.uji();
        } catch (DaoException e) {
            view.tampilkanGalat("Tidak dapat terhubung ke basis data (" + koneksi.getUrl() + ").");
            view.tampilkanGalat(e.getMessage());
            view.tampilkanPesan("Pastikan PostgreSQL berjalan, database 'labtrack' sudah dibuat, dan labtrack.sql sudah dijalankan.");
            return;
        }

        PeminjamanService service = new PeminjamanService(
                new MahasiswaDaoJdbc(koneksi),
                new LaboranDaoJdbc(koneksi),
                new AlatDaoJdbc(koneksi),
                new PeminjamanDaoJdbc(koneksi),
                new PengembalianDaoJdbc(koneksi),
                Clock.systemDefaultZone());

        new LabController(view, service).jalankan();
    }
}