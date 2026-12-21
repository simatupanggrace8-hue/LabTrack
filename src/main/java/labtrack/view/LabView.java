/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package labtrack.view;

/**
 *
 * @author Grace
 */
import java.util.List;

public interface LabView {

    void tampilkanMenu();

    /** Menampilkan pertanyaan lalu membaca satu baris masukan. */
    String tanya(String pertanyaan);

    void tampilkanPesan(String pesan);

    void tampilkanGalat(String pesan);

    void tampilkanDaftar(String judul, List<String> baris);
}
