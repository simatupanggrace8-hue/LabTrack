/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package labtrack.model;

/**
 *
 * @author Grace
 */
/** Kondisi alat saat dikembalikan. */
public enum KondisiAlat {
    BAIK("Baik"),
    RUSAK_RINGAN("Rusak ringan"),
    RUSAK_BERAT("Rusak berat");

    private final String label;

    KondisiAlat(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Alat yang rusak tidak bisa langsung dipinjam lagi. */
    public boolean bisaDipinjamLagi() {
        return this == BAIK;
    }

    /** Dipakai DAO untuk membaca teks dari basis data. */
    public static KondisiAlat dariLabel(String label) {
        for (KondisiAlat k : values()) {
            if (k.label.equalsIgnoreCase(label)) {
                return k;
            }
        }
        throw new AturanPinjamException("Kondisi alat tidak dikenal: " + label);
    }

    /** Dipakai Controller: 1 = Baik, 2 = Rusak ringan, 3 = Rusak berat. */
    public static KondisiAlat dariKode(int kode) {
        if (kode < 1 || kode > values().length) {
            throw new AturanPinjamException("Kode kondisi harus 1, 2, atau 3");
        }
        return values()[kode - 1];
    }
}

