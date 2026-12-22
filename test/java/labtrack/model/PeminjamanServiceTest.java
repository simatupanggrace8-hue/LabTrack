package labtrack.model; // Paket yang sama dengan kelas yang diuji.

/**
 * Pengujian aturan bisnis LabTrack. Memakai DAO memori (tanpa database)
 * dan jam yang dapat diatur, sehingga hasilnya selalu sama setiap dijalankan.
 *
 * @author Grace
 */
import static org.junit.jupiter.api.Assertions.assertEquals; // Memeriksa dua nilai sama.
import static org.junit.jupiter.api.Assertions.assertFalse; // Memeriksa nilai salah.
import static org.junit.jupiter.api.Assertions.assertThrows; // Memeriksa bahwa galat tertentu dilempar.
import static org.junit.jupiter.api.Assertions.assertTrue; // Memeriksa nilai benar.

import java.time.Clock; // Jam sistem.
import java.time.Instant; // Satu titik waktu.
import java.time.LocalDate; // Tanggal tanpa jam.
import java.time.ZoneId; // Zona waktu.
import labtrack.dao.AlatDaoMemori; // DAO alat di memori.
import labtrack.dao.LaboranDaoMemori; // DAO laboran di memori.
import labtrack.dao.MahasiswaDaoMemori; // DAO mahasiswa di memori.
import labtrack.dao.PeminjamanDaoMemori; // DAO peminjaman di memori.
import labtrack.dao.PengelolaTransaksiMemori; // Pengelola transaksi sederhana untuk pengujian.
import labtrack.dao.PengembalianDaoMemori; // DAO pengembalian di memori.
import org.junit.jupiter.api.BeforeEach; // Penanda method yang dijalankan sebelum tiap tes.
import org.junit.jupiter.api.Test; // Penanda method tes.

public class PeminjamanServiceTest { // Kumpulan tes untuk PeminjamanService.

    /** Jam palsu yang tanggalnya dapat diubah-ubah oleh tes. */
    static class JamPalsu extends Clock { // Turunan Clock khusus pengujian.
        private LocalDate tanggal; // Tanggal "hari ini" menurut jam palsu.

        JamPalsu(LocalDate tanggal) { // Membuat jam dengan tanggal awal.
            this.tanggal = tanggal; // Menyimpan tanggal awal.
        } // Akhir konstruktor.

        void atur(LocalDate baru) { // Mengubah tanggal hari ini.
            this.tanggal = baru; // Menyimpan tanggal baru.
        } // Akhir method atur.

        @Override // Mengisi kewajiban Clock.
        public ZoneId getZone() { // Zona waktu jam.
            return ZoneId.of("UTC"); // Memakai UTC agar konsisten.
        } // Akhir method getZone.

        @Override // Mengisi kewajiban Clock.
        public Clock withZone(ZoneId zona) { // Mengganti zona (tidak diperlukan).
            return this; // Mengembalikan jam yang sama.
        } // Akhir method withZone.

        @Override // Mengisi kewajiban Clock.
        public Instant instant() { // Waktu saat ini menurut jam palsu.
            return tanggal.atStartOfDay(ZoneId.of("UTC")).toInstant(); // Awal hari pada tanggal yang diatur.
        } // Akhir method instant.
    } // Akhir kelas JamPalsu.

    private JamPalsu jam; // Jam palsu yang dipakai setiap tes.
    private AlatDaoMemori alatDao; // DAO alat, disimpan agar stok dapat diperiksa.
    private PeminjamanService service; // Objek yang diuji.

    @BeforeEach // Dijalankan sebelum setiap tes agar data selalu bersih.
    void siapkan() { // Menyiapkan data awal.
        jam = new JamPalsu(LocalDate.of(2026, 12, 1)); // Hari ini = 1 Desember 2026.
        alatDao = new AlatDaoMemori(); // DAO alat baru yang kosong.
        service = new PeminjamanService( // Merakit Service dengan semua DAO memori.
                new MahasiswaDaoMemori(), new LaboranDaoMemori(), alatDao, // DAO mahasiswa, laboran, alat.
                new PeminjamanDaoMemori(), new PengembalianDaoMemori(), // DAO peminjaman dan pengembalian.
                new PengelolaTransaksiMemori(), jam); // Pengelola transaksi dan jam palsu.
        service.tambahMahasiswa(new Mahasiswa("2401", "Budi", "TRPL", "0811")); // Data mahasiswa contoh.
        service.tambahLaboran(new Laboran(1, "Sari", "0822", "sari@kampus.ac.id")); // Data laboran contoh.
        service.tambahAlat(new Alat(1, "Proyektor", "Elektronik", 2)); // Alat contoh stok 2.
        service.tambahAlat(new Alat(2, "Kabel HDMI", "Aksesoris", 5)); // Alat contoh stok 5.
        service.tambahAlat(new Alat(3, "Alat Habis", "Aksesoris", 0)); // Alat contoh stok 0.
        service.tambahAlat(new Alat(4, "Mouse", "Aksesoris", 5)); // Alat contoh stok 5.
    } // Akhir method siapkan.

    private int stok(int idAlat) { // Pembantu: membaca stok alat saat ini.
        return alatDao.cariById(idAlat).get().getStok(); // Mengambil alat dari DAO lalu membaca stoknya.
    } // Akhir method stok.

    @Test // Tes: NIM tidak boleh kembar.
    void nimDuplikatDitolak() { // Nama tes menjelaskan tujuannya.
        assertThrows(AturanPinjamException.class, // Harus dilempar galat aturan bisnis.
                () -> service.tambahMahasiswa(new Mahasiswa("2401", "Lain", "TRPL", "0"))); // NIM sudah ada.
    } // Akhir tes.

    @Test // Tes: peminjaman yang valid mengurangi stok.
    void pinjamBerhasilMengurangiStok() { // Nama tes.
        Peminjaman p = service.pinjam(1, "2401", 1); // Meminjam proyektor.
        assertEquals("2401", p.getNim()); // NIM peminjam tercatat benar.
        assertEquals(1, stok(1)); // Stok turun dari 2 menjadi 1.
    } // Akhir tes.

    @Test // Tes: alat dengan stok 0 tidak dapat dipinjam.
    void stokHabisDitolak() { // Nama tes.
        assertThrows(AturanPinjamException.class, () -> service.pinjam(1, "2401", 3)); // Stok 0 harus ditolak.
    } // Akhir tes.

    @Test // Tes: satu mahasiswa maksimal 2 pinjaman aktif.
    void pinjamanKetigaDitolak() { // Nama tes.
        service.pinjam(1, "2401", 1); // Pinjaman aktif pertama.
        service.pinjam(1, "2401", 2); // Pinjaman aktif kedua.
        assertThrows(AturanPinjamException.class, () -> service.pinjam(1, "2401", 4)); // Ketiga harus ditolak.
    } // Akhir tes.

    @Test // Tes: data yang sudah dipakai transaksi tidak boleh dihapus.
    void dataTerpakaiTidakBisaDihapus() { // Nama tes.
        service.pinjam(1, "2401", 1); // Membuat transaksi yang memakai data.
        assertThrows(AturanPinjamException.class, () -> service.hapusAlat(1)); // Alat terpakai.
        assertThrows(AturanPinjamException.class, () -> service.hapusMahasiswa("2401")); // Mahasiswa terpakai.
        assertThrows(AturanPinjamException.class, () -> service.hapusLaboran(1)); // Laboran terpakai.
    } // Akhir tes.

    @Test // Tes: kembali dalam kondisi baik menambah stok.
    void kembaliBaikMenambahStok() { // Nama tes.
        Peminjaman p = service.pinjam(1, "2401", 1); // Meminjam proyektor (stok menjadi 1).
        service.kembali(p.getIdPeminjaman(), 1, KondisiAlat.BAIK); // Mengembalikan dalam kondisi baik.
        assertEquals(2, stok(1)); // Stok kembali menjadi 2.
        assertTrue(service.sudahDikembalikan(p.getIdPeminjaman())); // Tercatat sudah dikembalikan.
    } // Akhir tes.

    @Test // Tes: satu peminjaman hanya boleh dikembalikan sekali.
    void kembaliGandaDitolak() { // Nama tes.
        Peminjaman p = service.pinjam(1, "2401", 1); // Meminjam alat.
        service.kembali(p.getIdPeminjaman(), 1, KondisiAlat.BAIK); // Pengembalian pertama.
        assertThrows(AturanPinjamException.class, // Pengembalian kedua harus ditolak.
                () -> service.kembali(p.getIdPeminjaman(), 1, KondisiAlat.BAIK)); // Peminjaman yang sama.
    } // Akhir tes.

    @Test // Tes: alat rusak tidak menambah stok.
    void kembaliRusakTidakMenambahStok() { // Nama tes.
        Peminjaman p = service.pinjam(1, "2401", 2); // Meminjam kabel (stok 5 menjadi 4).
        service.kembali(p.getIdPeminjaman(), 1, KondisiAlat.RUSAK_BERAT); // Kembali dalam keadaan rusak berat.
        assertEquals(4, stok(2)); // Stok tetap 4.
    } // Akhir tes.

    @Test // Tes: setelah mengembalikan, mahasiswa boleh meminjam lagi.
    void bisaPinjamLagiSetelahKembali() { // Nama tes.
        service.pinjam(1, "2401", 1); // Pinjaman pertama.
        Peminjaman kedua = service.pinjam(1, "2401", 2); // Pinjaman kedua (batas tercapai).
        service.kembali(kedua.getIdPeminjaman(), 1, KondisiAlat.BAIK); // Mengembalikan yang kedua.
        service.pinjam(1, "2401", 4); // Pinjaman baru harus berhasil.
        assertEquals(4, stok(4)); // Stok mouse berkurang menjadi 4.
    } // Akhir tes.

    @Test // Tes: pinjaman aktif lebih dari 7 hari memblokir pinjaman baru.
    void terlambatLebihDariTujuhHariMemblokir() { // Nama tes.
        service.pinjam(1, "2401", 1); // Meminjam pada 1 Desember.
        jam.atur(LocalDate.of(2026, 12, 9)); // Maju 8 hari.
        assertThrows(AturanPinjamException.class, () -> service.pinjam(1, "2401", 2)); // Harus ditolak.
    } // Akhir tes.

    @Test // Tes: tepat 7 hari masih diperbolehkan.
    void tepatTujuhHariMasihBoleh() { // Nama tes.
        service.pinjam(1, "2401", 1); // Meminjam pada 1 Desember.
        jam.atur(LocalDate.of(2026, 12, 8)); // Maju tepat 7 hari.
        service.pinjam(1, "2401", 2); // Tidak boleh dilempar galat.
        assertEquals(4, stok(2)); // Stok kabel berkurang.
    } // Akhir tes.

    @Test // Tes: mahasiswa dan laboran harus terdaftar.
    void pihakTidakTerdaftarDitolak() { // Nama tes.
        assertThrows(AturanPinjamException.class, () -> service.pinjam(1, "9999", 2)); // NIM tidak ada.
        assertThrows(AturanPinjamException.class, () -> service.pinjam(99, "2401", 2)); // Laboran tidak ada.
    } // Akhir tes.

    @Test // Tes: kondisi alat wajib diisi.
    void kondisiNullDitolak() { // Nama tes.
        Peminjaman p = service.pinjam(1, "2401", 1); // Meminjam alat.
        assertThrows(AturanPinjamException.class, // Kondisi kosong harus ditolak.
                () -> service.kembali(p.getIdPeminjaman(), 1, null)); // Kondisi null.
        assertFalse(service.sudahDikembalikan(p.getIdPeminjaman())); // Belum tercatat kembali.
    } // Akhir tes.
} // Akhir kelas PeminjamanServiceTest.
