package id.ac.gunadarma.nicky.inventaris.dao;

import id.ac.gunadarma.nicky.inventaris.model.Barang;
import id.ac.gunadarma.nicky.inventaris.model.Kategori;
import id.ac.gunadarma.nicky.inventaris.model.Kondisi;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrudTest {

    @BeforeAll
    static void pakaiDatabaseUji() {
        System.setProperty("db", "test");
    }

    @Test
    void kategoriDanBarangBisaDibuatDibacaDiubahDihapus() {
        KategoriDao kategoriDao = new KategoriDao();
        BarangDao barangDao = new BarangDao();

        Kategori jaringan = new Kategori("Jaringan", "Router dan switch");
        kategoriDao.simpan(jaringan);
        assertNotNull(jaringan.getId(), "id kategori harus terisi setelah persist");

        Barang router = new Barang();
        router.setKode("RTG-900");
        router.setNama("Router Uji");
        router.setKategori(jaringan);
        router.setStok(3);
        router.setSatuan("unit");
        router.setLokasi("Ruang Server");
        router.setKondisi(Kondisi.BAIK);
        router.setTanggalMasuk(LocalDate.of(2025, 1, 15));
        barangDao.simpan(router);

        List<Barang> hasilCari = barangDao.cari("router", null);
        assertEquals(1, hasilCari.size());
        assertEquals("Jaringan", hasilCari.get(0).getKategori().getNama());

        router.setNama("Router Uji Revisi");
        router.setStok(5);
        barangDao.ubah(router);
        Barang termuat = barangDao.cariId(router.getId());
        assertEquals("Router Uji Revisi", termuat.getNama());
        assertEquals(5, termuat.getStok());

        assertTrue(barangDao.kodeDipakai("rtg-900", null));
        assertTrue(barangDao.kodeDipakai("RTG-900", router.getId()) == false);

        assertEquals(1, kategoriDao.daftar().size());
        assertEquals(1, kategoriDao.jumlahBarang(jaringan.getId()));
        assertThrows(IllegalStateException.class, () -> kategoriDao.hapus(jaringan.getId()));

        barangDao.hapus(router.getId());
        assertEquals(0, barangDao.jumlah());
        kategoriDao.hapus(jaringan.getId());
        assertEquals(0, kategoriDao.daftar().size());
    }
}
