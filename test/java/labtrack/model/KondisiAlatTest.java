package labtrack.model; // Paket yang sama dengan kelas yang diuji.

/**
 * Pengujian enum KondisiAlat dan kelas Alat.
 *
 * @author Grace
 */
import static org.junit.jupiter.api.Assertions.assertEquals; // Memeriksa dua nilai sama.
import static org.junit.jupiter.api.Assertions.assertFalse; // Memeriksa nilai salah.
import static org.junit.jupiter.api.Assertions.assertThrows; // Memeriksa galat dilempar.
import static org.junit.jupiter.api.Assertions.assertTrue; // Memeriksa nilai benar.

import org.junit.jupiter.api.Test; // Penanda method tes.

public class KondisiAlatTest { // Kumpulan tes untuk KondisiAlat dan Alat.

    @Test // Tes: kode menu 1 sampai 3 dipetakan ke kondisi yang benar.
    void kodeDipetakanKeKondisi() { // Nama tes.
        assertEquals(KondisiAlat.BAIK, KondisiAlat.dariKode(1)); // 1 = Baik.
        assertEquals(KondisiAlat.RUSAK_RINGAN, KondisiAlat.dariKode(2)); // 2 = Rusak ringan.
        assertEquals(KondisiAlat.RUSAK_BERAT, KondisiAlat.dariKode(3)); // 3 = Rusak berat.
    } // Akhir tes.

    @Test // Tes: hanya kondisi BAIK yang menambah stok.
    void hanyaBaikBisaDipinjamLagi() { // Nama tes.
        assertTrue(KondisiAlat.BAIK.bisaDipinjamLagi()); // Baik: boleh.
        assertFalse(KondisiAlat.RUSAK_RINGAN.bisaDipinjamLagi()); // Rusak ringan: tidak.
        assertFalse(KondisiAlat.RUSAK_BERAT.bisaDipinjamLagi()); // Rusak berat: tidak.
    } // Akhir tes.

    @Test // Tes: stok alat berkurang dan bertambah sesuai perintah.
    void stokAlatBerubah() { // Nama tes.
        Alat alat = new Alat(1, "Mouse", "Aksesoris", 1); // Alat dengan stok 1.
        alat.kurangiStok(); // Dipinjam.
        assertEquals(0, alat.getStok()); // Stok menjadi 0.
        assertFalse(alat.tersedia()); // Tidak tersedia lagi.
        alat.tambahStok(); // Dikembalikan.
        assertTrue(alat.tersedia()); // Tersedia kembali.
    } // Akhir tes.

    @Test // Tes: stok 0 tidak dapat dikurangi lagi.
    void kurangiStokKosongDitolak() { // Nama tes.
        Alat alat = new Alat(1, "Mouse", "Aksesoris", 0); // Alat dengan stok 0.
        assertThrows(RuntimeException.class, alat::kurangiStok); // Harus dilempar galat.
    } // Akhir tes.
} // Akhir kelas KondisiAlatTest.
