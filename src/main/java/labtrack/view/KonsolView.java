/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package labtrack.view;

/**
 *
 * @author Grace
 */
import java.util.List;
import java.util.Scanner;

public class KonsolView implements LabView {

    private final Scanner masukan = new Scanner(System.in);

    @Override
    public void tampilkanMenu() {
        System.out.println();
        System.out.println("===== LabTrack =====");
        System.out.println(" 1. Tambah mahasiswa");
        System.out.println(" 2. Tambah laboran");
        System.out.println(" 3. Tambah alat");
        System.out.println(" 4. Daftar mahasiswa");
        System.out.println(" 5. Daftar laboran");
        System.out.println(" 6. Daftar alat");
        System.out.println(" 7. Pinjam alat");
        System.out.println(" 8. Kembalikan alat");
        System.out.println(" 9. Riwayat peminjaman mahasiswa");
        System.out.println("10. Alat yang belum dikembalikan");
        System.out.println("11. Hapus mahasiswa");
        System.out.println("12. Hapus laboran");
        System.out.println("13. Hapus alat");
        System.out.println(" 0. Keluar");
    }

    @Override
    public String tanya(String pertanyaan) {
        System.out.print(pertanyaan + ": ");
        if (!masukan.hasNextLine()) {
            return "0"; // masukan habis (Ctrl+D): anggap keluar
        }
        return masukan.nextLine().trim();
    }

    @Override
    public void tampilkanPesan(String pesan) {
        System.out.println(pesan);
    }

    @Override
    public void tampilkanGalat(String pesan) {
        System.out.println("[GALAT] " + pesan);
    }

    @Override
    public void tampilkanDaftar(String judul, List<String> baris) {
        System.out.println("--- " + judul + " ---");
        if (baris.isEmpty()) {
            System.out.println("(kosong)");
        }
        for (String b : baris) {
            System.out.println(b);
        }
    }
}

