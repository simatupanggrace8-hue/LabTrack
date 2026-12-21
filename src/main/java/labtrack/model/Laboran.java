/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package labtrack.model;

/**
 *
 * @author Grace
 */
public class Laboran {

    private final int idLaboran;
    private final String namaLaboran;
    private final String noTelepon;
    private final String email;

    public Laboran(int idLaboran, String namaLaboran, String noTelepon, String email) {
        if (idLaboran <= 0) {
            throw new AturanPinjamException("ID laboran harus lebih dari 0");
        }
        if (namaLaboran == null || namaLaboran.isBlank()) {
            throw new AturanPinjamException("Nama laboran tidak boleh kosong");
        }
        this.idLaboran = idLaboran;
        this.namaLaboran = namaLaboran.trim();
        this.noTelepon = noTelepon == null ? "" : noTelepon.trim();
        this.email = email == null ? "" : email.trim();
    }

    public int getIdLaboran() {
        return idLaboran;
    }

    public String getNamaLaboran() {
        return namaLaboran;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return idLaboran + " | " + namaLaboran + " | " + noTelepon + " | " + email;
    }
}
