package id.ac.gunadarma.nicky.inventaris.config;

import id.ac.gunadarma.nicky.inventaris.model.Barang;
import id.ac.gunadarma.nicky.inventaris.model.Kategori;
import id.ac.gunadarma.nicky.inventaris.model.Kondisi;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDate;
import java.util.List;

/**
 * Data contoh hanya diisi saat tabel barang masih kosong, supaya aplikasi
 * langsung bisa didemokan tanpa import SQL manual.
 */
public final class SeedData {

    private SeedData() {
    }

    public static void jalankan() {
        try (Session session = HibernateUtil.open()) {
            Long jumlah = session.createQuery("select count(b) from Barang b", Long.class).uniqueResult();
            if (jumlah != null && jumlah > 0) {
                return;
            }
            Transaction tx = session.beginTransaction();

            Kategori komputer = new Kategori("Komputer dan Laptop", "Perangkat komputasi untuk praktikum");
            Kategori jaringan = new Kategori("Jaringan", "Router, switch, dan access point");
            Kategori kelas = new Kategori("Perangkat Kelas", "Proyektor dan perangkat presentasi");
            Kategori alat = new Kategori("Alat Praktikum", "Peralatan untuk kegiatan di laboratorium");
            Kategori aksesoris = new Kategori("Aksesoris", "Kabel, adaptor, dan perlengkapan pendukung");

            List.of(komputer, jaringan, kelas, alat, aksesoris).forEach(session::persist);

            tambah(session, "LPT-001", "Lenovo ThinkPad T14 Gen 3", komputer, 8, "unit", "Lab RPL 2", Kondisi.BAIK, "2024-08-12");
            tambah(session, "LPT-002", "ASUS VivoBook 14 A1404", komputer, 12, "unit", "Lab RPL 1", Kondisi.BAIK, "2024-08-12");
            tambah(session, "LPT-003", "Acer Aspire 3 A314", komputer, 4, "unit", "Gudang Lab", Kondisi.RUSAK_RINGAN, "2023-02-20");
            tambah(session, "DSK-001", "PC Desktop Rakitan i5-12400", komputer, 20, "unit", "Lab RPL 2", Kondisi.BAIK, "2024-09-02");

            tambah(session, "RTG-001", "MikroTik hAP ac2", jaringan, 5, "unit", "Ruang Server", Kondisi.BAIK, "2024-03-15");
            tambah(session, "SWT-001", "Cisco Catalyst 2960 24 Port", jaringan, 2, "unit", "Ruang Server", Kondisi.BAIK, "2023-11-08");
            tambah(session, "APC-001", "TP-Link EAP225", jaringan, 6, "unit", "Plafon Lab", Kondisi.BAIK, "2024-05-21");
            tambah(session, "KBL-002", "Kabel UTP Cat6 305 m", aksesoris, 3, "roll", "Gudang Lab", Kondisi.BAIK, "2025-01-14");

            tambah(session, "PJK-001", "Epson EB-X06", kelas, 3, "unit", "Lab RPL 1", Kondisi.BAIK, "2024-07-30");
            tambah(session, "PJK-002", "BenQ MX560", kelas, 1, "unit", "Lab RPL 2", Kondisi.RUSAK_BERAT, "2022-09-05");
            tambah(session, "LAY-001", "Layar Proyektor Tripod 70 inci", kelas, 2, "unit", "Gudang Lab", Kondisi.BAIK, "2023-06-11");

            tambah(session, "ARD-001", "Arduino Uno R3", alat, 15, "unit", "Lemari Praktikum", Kondisi.BAIK, "2025-02-03");
            tambah(session, "MTR-001", "Multimeter Digital Sanwa CD800a", alat, 7, "unit", "Lemari Praktikum", Kondisi.BAIK, "2024-10-19");
            tambah(session, "SLD-001", "Solder Station Atten ST-80", alat, 4, "unit", "Meja Praktikum", Kondisi.RUSAK_RINGAN, "2023-04-27");

            tambah(session, "KBL-001", "Kabel HDMI 2.0 3 m", aksesoris, 24, "unit", "Gudang Lab", Kondisi.BAIK, "2025-03-08");
            tambah(session, "ADP-001", "Adaptor USB-C ke HDMI", aksesoris, 9, "unit", "Gudang Lab", Kondisi.BAIK, "2025-03-08");

            tx.commit();
        }
    }

    private static void tambah(Session session, String kode, String nama, Kategori kategori,
                               int stok, String satuan, String lokasi, Kondisi kondisi, String tanggal) {
        Barang barang = new Barang();
        barang.setKode(kode);
        barang.setNama(nama);
        barang.setKategori(kategori);
        barang.setStok(stok);
        barang.setSatuan(satuan);
        barang.setLokasi(lokasi);
        barang.setKondisi(kondisi);
        barang.setTanggalMasuk(LocalDate.parse(tanggal));
        session.persist(barang);
    }
}
