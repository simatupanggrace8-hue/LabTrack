package labtrack.controller; // Paket yang sama dengan kelas yang diuji.

/**
 * Pengujian LabController memakai tampilan palsu (tanpa layar dan keyboard)
 * dan DAO memori (tanpa database).
 *
 * @author Grace
 */
import static org.junit.jupiter.api.Assertions.assertEquals; // Memeriksa dua nilai sama.
import static org.junit.jupiter.api.Assertions.assertFalse; // Memeriksa nilai salah.
import static org.junit.jupiter.api.Assertions.assertTrue; // Memeriksa nilai benar.

import java.time.Clock; // Jam sistem.
import java.util.ArrayDeque; // Antrean jawaban palsu.
import java.util.ArrayList; // Daftar yang dapat bertambah.
import java.util.List; // Tipe daftar.
import java.util.Queue; // Tipe antrean.
import labtrack.dao.AlatDaoMemori; // DAO alat di memori.
import labtrack.dao.LaboranDaoMemori; // DAO laboran di memori.
import labtrack.dao.MahasiswaDaoMemori; // DAO mahasiswa di memori.
import labtrack.dao.PeminjamanDaoMemori; // DAO peminjaman di memori.
import labtrack.dao.PengelolaTransaksiMemori; // Pengelola transaksi untuk pengujian.
import labtrack.dao.PengembalianDaoMemori; // DAO pengembalian di memori.
import labtrack.model.PeminjamanService; // Service yang diuji bersama controller.
import labtrack.view.LabView; // Kontrak tampilan.
import org.junit.jupiter.api.BeforeEach; // Dijalankan sebelum tiap tes.
import org.junit.jupiter.api.Test; // Penanda method tes.

public class LabControllerTest { // Kumpulan tes untuk LabController.

    /** Tampilan palsu: jawaban diambil dari antrean, keluaran dicatat di daftar. */
    static class ViewPalsu implements LabView { // Mengisi kontrak LabView untuk pengujian.
        final Queue<String> jawaban = new ArrayDeque<>(); // Jawaban yang akan "diketik" pengguna.
        final List<String> pesan = new ArrayList<>(); // Pesan biasa yang ditampilkan.
        final List<String> galat = new ArrayList<>(); // Pesan galat yang ditampilkan.

        @Override // Mengisi kontrak LabView.
        public void tampilkanMenu() { // Menu tidak perlu dicatat.
        } // Akhir method tampilkanMenu.

        @Override // Mengisi kontrak LabView.
        public String tanya(String pertanyaan) { // Mengambil jawaban berikutnya.
            return jawaban.isEmpty() ? "0" : jawaban.poll(); // Bila habis, anggap keluar.
        } // Akhir method tanya.

        @Override // Mengisi kontrak LabView.
        public void tampilkanPesan(String teks) { // Mencatat pesan biasa.
            pesan.add(teks); // Disimpan agar bisa diperiksa tes.
        } // Akhir method tampilkanPesan.

        @Override // Mengisi kontrak LabView.
        public void tampilkanGalat(String teks) { // Mencatat pesan galat.
            galat.add(teks); // Disimpan agar bisa diperiksa tes.
        } // Akhir method tampilkanGalat.

        @Override // Mengisi kontrak LabView.
        public void tampilkanDaftar(String judul, List<String> baris) { // Mencatat daftar.
            pesan.add(judul + ":" + baris.size()); // Hanya judul dan jumlah baris yang dicatat.
        } // Akhir method tampilkanDaftar.
    } // Akhir kelas ViewPalsu.

    private ViewPalsu view; // Tampilan palsu yang dipakai tes.
    private LabController controller; // Objek yang diuji.

    @BeforeEach // Dijalankan sebelum setiap tes.
    void siapkan() { // Menyiapkan controller baru yang bersih.
        view = new ViewPalsu(); // Tampilan palsu baru.
        PeminjamanService service = new PeminjamanService( // Service dengan DAO memori.
                new MahasiswaDaoMemori(), new LaboranDaoMemori(), new AlatDaoMemori(), // DAO data utama.
                new PeminjamanDaoMemori(), new PengembalianDaoMemori(), // DAO transaksi.
                new PengelolaTransaksiMemori(), Clock.systemDefaultZone()); // Transaksi dan jam sistem.
        controller = new LabController(view, service); // Merakit controller.
    } // Akhir method siapkan.

    private void ketik(String... isi) { // Pembantu: mengisi antrean jawaban.
        for (String s : isi) { // Mengulang setiap jawaban.
            view.jawaban.add(s); // Memasukkan ke antrean.
        }
    } // Akhir method ketik.

    @Test // Tes: perintah 0 menghentikan aplikasi.
    void perintahNolBerhenti() { // Nama tes.
        assertFalse(controller.proses("0")); // Harus mengembalikan false.
    } // Akhir tes.

    @Test // Tes: menambah mahasiswa berhasil.
    void tambahMahasiswaBerhasil() { // Nama tes.
        ketik("2401", "Budi", "TRPL", "0811"); // Jawaban untuk empat pertanyaan.
        assertTrue(controller.proses("1")); // Aplikasi tetap berjalan.
        assertEquals("Mahasiswa tersimpan.", view.pesan.get(0)); // Pesan sukses tampil.
    } // Akhir tes.

    @Test // Tes: huruf pada isian angka menghasilkan pesan galat, bukan crash.
    void masukanBukanAngkaDitangani() { // Nama tes.
        ketik("abc"); // ID laboran diisi huruf.
        assertTrue(controller.proses("2")); // Aplikasi tetap berjalan.
        assertEquals("Masukan harus berupa angka", view.galat.get(0)); // Galat ditampilkan.
    } // Akhir tes.

    @Test // Tes: pelanggaran aturan bisnis ditampilkan sebagai galat.
    void aturanBisnisDilaporkan() { // Nama tes.
        ketik("1", "9999", "1"); // Pinjam dengan laboran, NIM, alat yang tidak ada.
        controller.proses("7"); // Menjalankan menu pinjam.
        assertEquals(1, view.galat.size()); // Tepat satu galat tampil.
    } // Akhir tes.

    @Test // Tes: nomor menu yang tidak dikenal dilaporkan.
    void perintahTidakDikenal() { // Nama tes.
        assertTrue(controller.proses("99")); // Aplikasi tetap berjalan.
        assertEquals("Perintah tidak dikenal: 99", view.galat.get(0)); // Galat ditampilkan.
    } // Akhir tes.
} // Akhir kelas LabControllerTest.
