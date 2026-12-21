-- LabTrack - Sistem Peminjaman Alat Laboratorium Komputer

CREATE TABLE IF NOT EXISTS mahasiswa (
    nim          VARCHAR(20)  PRIMARY KEY,
    nama         VARCHAR(100) NOT NULL,
    prodi        VARCHAR(100) NOT NULL,
    no_telepon   VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS laboran (
    id_laboran    INT          PRIMARY KEY,
    nama_laboran  VARCHAR(100) NOT NULL,
    no_telepon    VARCHAR(20),
    email         VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS alat (
    id_alat    INT          PRIMARY KEY,
    nama_alat  VARCHAR(100) NOT NULL,
    kategori   VARCHAR(50),
    stok       INT          NOT NULL CHECK (stok >= 0)    
);

CREATE TABLE IF NOT EXISTS peminjaman (
    id_peminjaman  SERIAL      PRIMARY KEY,
    id_alat        INT         NOT NULL REFERENCES alat (id_alat),
    id_laboran     INT         NOT NULL REFERENCES laboran (id_laboran),
    nim            VARCHAR(20) NOT NULL REFERENCES mahasiswa (nim),
    tanggal_pinjam DATE        NOT NULL
);

CREATE TABLE IF NOT EXISTS pengembalian (
    id_pengembalian SERIAL      PRIMARY KEY,
    id_peminjaman   INT         NOT NULL UNIQUE             -- satu peminjaman, maksimal satu pengembalian
                                REFERENCES peminjaman (id_peminjaman),
    id_laboran      INT         NOT NULL REFERENCES laboran (id_laboran),
    tanggal_kembali DATE        NOT NULL,
    kondisi_alat    VARCHAR(20) NOT NULL
                    CHECK (kondisi_alat IN ('Baik', 'Rusak ringan', 'Rusak berat'))
);

-- Contoh Data

INSERT INTO mahasiswa (nim, nama, prodi, no_telepon) VALUES
    ('41425038', 'Grace Charity Siamatupang', 'TRPL', '081200000001'),
    ('41425033', 'Johanes Rizky Sembiring',   'TRPL', '081200000002'),
    ('41425020', 'May Cristin Hutagalung',    'TRPL', '081200000003')
ON CONFLICT (nim) DO NOTHING;

INSERT INTO laboran (id_laboran, nama_laboran, no_telepon, email) VALUES
    (1, 'Laboran Satu', '081300000001', 'laboran1@del.ac.id')
ON CONFLICT (id_laboran) DO NOTHING;

INSERT INTO alat (id_alat, nama_alat, kategori, stok) VALUES
    (1, 'Proyektor',   'Elektronik', 3),
    (2, 'Kabel HDMI',  'Aksesori',   10),
    (3, 'Mouse',       'Aksesori',   10)
ON CONFLICT (id_alat) DO NOTHING;

SELECT * FROM alat;