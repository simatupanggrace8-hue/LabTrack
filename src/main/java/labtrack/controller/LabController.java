/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package labtrack.controller;

/**
 *
 * @author Grace
 */
import java.util.ArrayList;
import java.util.List;
import labtrack.dao.DaoException;
import labtrack.model.Alat;
import labtrack.model.AturanPinjamException;
import labtrack.model.KondisiAlat;
import labtrack.model.Laboran;
import labtrack.model.Mahasiswa;
import labtrack.model.Peminjaman;
import labtrack.model.PeminjamanService;
import labtrack.view.LabView;

/** Menerima perintah dari View, memanggil Service, dan menampilkan hasilnya. */
public class LabController {

    private final LabView view;
    private final PeminjamanService service;

    public LabController(LabView view, PeminjamanService service) {
        this.view = view;
        this.service = service;
    }

    /** Perulangan utama: tampilkan menu, baca perintah, proses, sampai pengguna memilih keluar. */
    public void jalankan() {
        boolean lanjut = true;
        while (lanjut) {
            view.tampilkanMenu();
            lanjut = proses(view.tanya("Pilih perintah"));
        }
        view.tampilkanPesan("Terima kasih.");
    }

    /** Memproses satu perintah. Mengembalikan false bila aplikasi harus berhenti. */
    public boolean proses(String perintah) {
        if (perintah.equals("0")) {
            return false;
        }
        try {
            jalankanPerintah(perintah);
        } catch (AturanPinjamException e) {
            view.tampilkanGalat(e.getMessage());
        } catch (DaoException e) {
            view.tampilkanGalat("Masalah penyimpanan data: " + e.getMessage());
        } catch (NumberFormatException e) {
            view.tampilkanGalat("Masukan harus berupa angka");
        }
        return true;
    }

    private void jalankanPerintah(String perintah) {
        switch (perintah) {
            case "1" -> tambahMahasiswa();
            case "2" -> tambahLaboran();
            case "3" -> tambahAlat();
            case "4" -> tampilkan("Daftar Mahasiswa", service.daftarMahasiswa());
            case "5" -> tampilkan("Daftar Laboran", service.daftarLaboran());
            case "6" -> tampilkan("Daftar Alat", service.daftarAlat());
            case "7" -> pinjam();
            case "8" -> kembali();
            case "9" -> riwayat();
            case "10" -> tampilkan("Belum Dikembalikan", service.belumKembali());
            case "11" -> hapusMahasiswa();
            case "12" -> hapusLaboran();
            case "13" -> hapusAlat();
            default -> view.tampilkanGalat("Perintah tidak dikenal: " + perintah);
        }
    }

    private void tambahMahasiswa() {
        String nim = view.tanya("NIM");
        String nama = view.tanya("Nama");
        String prodi = view.tanya("Prodi");
        String telepon = view.tanya("No. telepon");
        service.tambahMahasiswa(new Mahasiswa(nim, nama, prodi, telepon));
        view.tampilkanPesan("Mahasiswa tersimpan.");
    }

    private void tambahLaboran() {
        int id = angka("ID laboran");
        String nama = view.tanya("Nama laboran");
        String telepon = view.tanya("No. telepon");
        String email = view.tanya("Email");
        service.tambahLaboran(new Laboran(id, nama, telepon, email));
        view.tampilkanPesan("Laboran tersimpan.");
    }

    private void tambahAlat() {
        int id = angka("ID alat");
        String nama = view.tanya("Nama alat");
        String kategori = view.tanya("Kategori");
        int stok = angka("Stok");
        service.tambahAlat(new Alat(id, nama, kategori, stok));
        view.tampilkanPesan("Alat tersimpan.");
    }

    private void pinjam() {
        int idLaboran = angka("ID laboran");
        String nim = view.tanya("NIM");
        int idAlat = angka("ID alat");
        Peminjaman p = service.pinjam(idLaboran, nim, idAlat);
        view.tampilkanPesan("Peminjaman berhasil. ID peminjaman: " + p.getIdPeminjaman());
    }

    private void kembali() {
        int idPeminjaman = angka("ID peminjaman");
        int idLaboran = angka("ID laboran");
        KondisiAlat kondisi = KondisiAlat.dariKode(angka("Kondisi alat (1=Baik, 2=Rusak ringan, 3=Rusak berat)"));
        service.kembali(idPeminjaman, idLaboran, kondisi);
        view.tampilkanPesan("Pengembalian tercatat.");
    }

    private void riwayat() {
        String nim = view.tanya("NIM");
        List<String> baris = new ArrayList<>();
        for (Peminjaman p : service.riwayat(nim)) {
            String status = service.sudahDikembalikan(p.getIdPeminjaman()) ? "dikembalikan" : "belum kembali";
            baris.add(p + " | " + status);
        }
        view.tampilkanDaftar("Riwayat " + nim, baris);
    }

    private void hapusMahasiswa() {
        service.hapusMahasiswa(view.tanya("NIM"));
        view.tampilkanPesan("Mahasiswa dihapus.");
    }

    private void hapusLaboran() {
        service.hapusLaboran(angka("ID laboran"));
        view.tampilkanPesan("Laboran dihapus.");
    }

    private void hapusAlat() {
        service.hapusAlat(angka("ID alat"));
        view.tampilkanPesan("Alat dihapus.");
    }

    private int angka(String pertanyaan) {
        return Integer.parseInt(view.tanya(pertanyaan));
    }

    private void tampilkan(String judul, List<?> data) {
        List<String> baris = new ArrayList<>();
        for (Object o : data) {
            baris.add(o.toString());
        }
        view.tampilkanDaftar(judul, baris);
    }
}
