/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package labtrack.model;

/**
 *
 * @author Grace
 */
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import labtrack.dao.AlatDao;
import labtrack.dao.LaboranDao;
import labtrack.dao.MahasiswaDao;
import labtrack.dao.PeminjamanDao;
import labtrack.dao.PengembalianDao;

/** Menerapkan seluruh aturan bisnis LabTrack. Tidak mengenal tampilan maupun JDBC. */
public class PeminjamanService {

    public static final int MAKS_PINJAMAN_AKTIF = 2;
    public static final int MAKS_HARI_PINJAM = 7;

    private final MahasiswaDao mahasiswaDao;
    private final LaboranDao laboranDao;
    private final AlatDao alatDao;
    private final PeminjamanDao peminjamanDao;
    private final PengembalianDao pengembalianDao;
    private final Clock jam;

    public PeminjamanService(MahasiswaDao mahasiswaDao, LaboranDao laboranDao, AlatDao alatDao,
                             PeminjamanDao peminjamanDao, PengembalianDao pengembalianDao, Clock jam) {
        this.mahasiswaDao = mahasiswaDao;
        this.laboranDao = laboranDao;
        this.alatDao = alatDao;
        this.peminjamanDao = peminjamanDao;
        this.pengembalianDao = pengembalianDao;
        this.jam = jam;
    }

    // ---------- Data master: tambah ----------

    public void tambahMahasiswa(Mahasiswa mahasiswa) {
        if (mahasiswaDao.cariByNim(mahasiswa.getNim()).isPresent()) {
            throw new AturanPinjamException("NIM sudah terdaftar: " + mahasiswa.getNim());
        }
        mahasiswaDao.simpan(mahasiswa);
    }

    public void tambahLaboran(Laboran laboran) {
        if (laboranDao.cariById(laboran.getIdLaboran()).isPresent()) {
            throw new AturanPinjamException("ID laboran sudah terdaftar: " + laboran.getIdLaboran());
        }
        laboranDao.simpan(laboran);
    }

    public void tambahAlat(Alat alat) {
        if (alatDao.cariById(alat.getIdAlat()).isPresent()) {
            throw new AturanPinjamException("ID alat sudah terdaftar: " + alat.getIdAlat());
        }
        alatDao.simpan(alat);
    }

    // ---------- Data master: lihat ----------

    public List<Mahasiswa> daftarMahasiswa() {
        return mahasiswaDao.semua();
    }

    public List<Laboran> daftarLaboran() {
        return laboranDao.semua();
    }

    public List<Alat> daftarAlat() {
        return alatDao.semua();
    }

    // ---------- Data master: hapus ----------

    public void hapusMahasiswa(String nim) {
        cariMahasiswa(nim);
        if (peminjamanDao.adaByNim(nim)) {
            throw new AturanPinjamException("Mahasiswa tidak dapat dihapus karena sudah dipakai pada peminjaman");
        }
        mahasiswaDao.hapus(nim);
    }

    public void hapusLaboran(int idLaboran) {
        cariLaboran(idLaboran);
        if (peminjamanDao.adaByLaboran(idLaboran) || pengembalianDao.adaByLaboran(idLaboran)) {
            throw new AturanPinjamException("Laboran tidak dapat dihapus karena sudah dipakai pada transaksi");
        }
        laboranDao.hapus(idLaboran);
    }

    public void hapusAlat(int idAlat) {
        cariAlat(idAlat);
        if (peminjamanDao.adaByAlat(idAlat)) {
            throw new AturanPinjamException("Alat tidak dapat dihapus karena sudah dipakai pada peminjaman");
        }
        alatDao.hapus(idAlat);
    }

    // ---------- Peminjaman ----------

    public Peminjaman pinjam(int idLaboran, String nim, int idAlat) {
        cariLaboran(idLaboran);
        cariMahasiswa(nim);
        Alat alat = cariAlat(idAlat);

        if (!alat.tersedia()) {
            throw new AturanPinjamException("Peminjaman ditolak: stok alat habis");
        }
        periksaBatasPeminjaman(nim);

        Peminjaman tersimpan = peminjamanDao.simpan(
                new Peminjaman(0, idAlat, idLaboran, nim, hariIni()));
        alat.kurangiStok();
        alatDao.perbarui(alat);
        return tersimpan;
    }

    private void periksaBatasPeminjaman(String nim) {
        List<Peminjaman> aktif = pinjamanAktif(nim);
        if (aktif.size() >= MAKS_PINJAMAN_AKTIF) {
            throw new AturanPinjamException("Peminjaman ditolak: mahasiswa sudah memiliki "
                    + MAKS_PINJAMAN_AKTIF + " pinjaman aktif");
        }
        for (Peminjaman p : aktif) {
            long hari = ChronoUnit.DAYS.between(p.getTanggalPinjam(), hariIni());
            if (hari > MAKS_HARI_PINJAM) {
                throw new AturanPinjamException("Peminjaman ditolak: pinjaman #" + p.getIdPeminjaman()
                        + " sudah lebih dari " + MAKS_HARI_PINJAM + " hari dan belum dikembalikan");
            }
        }
    }

    // ---------- Pengembalian ----------

    public Pengembalian kembali(int idPeminjaman, int idLaboran, KondisiAlat kondisi) {
        Peminjaman peminjaman = peminjamanDao.cariById(idPeminjaman)
                .orElseThrow(() -> new AturanPinjamException("Peminjaman tidak terdaftar: " + idPeminjaman));
        cariLaboran(idLaboran);
        if (kondisi == null) {
            throw new AturanPinjamException("Kondisi alat wajib diisi");
        }
        if (sudahDikembalikan(idPeminjaman)) {
            throw new AturanPinjamException("Peminjaman #" + idPeminjaman + " sudah pernah dikembalikan");
        }
        LocalDate hariIni = hariIni();
        if (hariIni.isBefore(peminjaman.getTanggalPinjam())) {
            throw new AturanPinjamException("Tanggal kembali tidak boleh lebih awal dari tanggal pinjam");
        }

        Pengembalian tersimpan = pengembalianDao.simpan(
                new Pengembalian(0, idPeminjaman, idLaboran, hariIni, kondisi));
        if (kondisi.bisaDipinjamLagi()) {
            Alat alat = cariAlat(peminjaman.getIdAlat());
            alat.tambahStok();
            alatDao.perbarui(alat);
        }
        return tersimpan;
    }

    // ---------- Riwayat ----------

    public boolean sudahDikembalikan(int idPeminjaman) {
        return pengembalianDao.cariByPeminjaman(idPeminjaman).isPresent();
    }

    public List<Peminjaman> riwayat(String nim) {
        cariMahasiswa(nim);
        return peminjamanDao.cariByNim(nim);
    }

    public List<Peminjaman> belumKembali() {
        List<Peminjaman> hasil = new ArrayList<>();
        for (Peminjaman p : peminjamanDao.semua()) {
            if (!sudahDikembalikan(p.getIdPeminjaman())) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    // ---------- Bantuan ----------

    private List<Peminjaman> pinjamanAktif(String nim) {
        List<Peminjaman> aktif = new ArrayList<>();
        for (Peminjaman p : peminjamanDao.cariByNim(nim)) {
            if (!sudahDikembalikan(p.getIdPeminjaman())) {
                aktif.add(p);
            }
        }
        return aktif;
    }

    private Mahasiswa cariMahasiswa(String nim) {
        return mahasiswaDao.cariByNim(nim)
                .orElseThrow(() -> new AturanPinjamException("Mahasiswa tidak terdaftar: " + nim));
    }

    private Laboran cariLaboran(int idLaboran) {
        return laboranDao.cariById(idLaboran)
                .orElseThrow(() -> new AturanPinjamException("Laboran tidak terdaftar: " + idLaboran));
    }

    private Alat cariAlat(int idAlat) {
        return alatDao.cariById(idAlat)
                .orElseThrow(() -> new AturanPinjamException("Alat tidak terdaftar: " + idAlat));
    }

    private LocalDate hariIni() {
        return LocalDate.now(jam);
    }
}
