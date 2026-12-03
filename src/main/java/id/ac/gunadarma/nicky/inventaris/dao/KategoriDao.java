package id.ac.gunadarma.nicky.inventaris.dao;

import id.ac.gunadarma.nicky.inventaris.config.HibernateUtil;
import id.ac.gunadarma.nicky.inventaris.model.Kategori;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class KategoriDao {

    /** Kategori beserta jumlah barang, dipakai langsung oleh tabel kategori. */
    public record Baris(Kategori kategori, long jumlahBarang) {
    }

    public List<Baris> daftar() {
        try (Session session = HibernateUtil.open()) {
            List<Object[]> rows = session.createQuery(
                            "select k, count(b.id) from Kategori k left join k.barang b "
                                    + "group by k order by k.nama", Object[].class)
                    .getResultList();
            List<Baris> hasil = new ArrayList<>();
            for (Object[] row : rows) {
                hasil.add(new Baris((Kategori) row[0], (Long) row[1]));
            }
            return hasil;
        }
    }

    public List<Kategori> semua() {
        try (Session session = HibernateUtil.open()) {
            return session.createQuery("from Kategori order by nama", Kategori.class).getResultList();
        }
    }

    public void simpan(Kategori kategori) {
        dalamTransaksi(session -> session.persist(kategori));
    }

    public void ubah(Kategori kategori) {
        dalamTransaksi(session -> session.merge(kategori));
    }

    public void hapus(Long id) {
        long jumlah = jumlahBarang(id);
        if (jumlah > 0) {
            throw new IllegalStateException(
                    "Kategori masih dipakai oleh " + jumlah + " barang. Pindahkan barangnya dulu.");
        }
        dalamTransaksi(session -> {
            Kategori kategori = session.get(Kategori.class, id);
            if (kategori != null) {
                session.remove(kategori);
            }
        });
    }

    public long jumlahBarang(Long kategoriId) {
        try (Session session = HibernateUtil.open()) {
            Query<Long> query = session.createQuery(
                    "select count(b) from Barang b where b.kategori.id = :id", Long.class);
            return query.setParameter("id", kategoriId).uniqueResult();
        }
    }

    public boolean namaDipakai(String nama, Long kecualiId) {
        try (Session session = HibernateUtil.open()) {
            String hql = kecualiId == null
                    ? "select count(k) from Kategori k where lower(k.nama) = :nama"
                    : "select count(k) from Kategori k where lower(k.nama) = :nama and k.id <> :id";
            Query<Long> query = session.createQuery(hql, Long.class)
                    .setParameter("nama", nama.trim().toLowerCase());
            if (kecualiId != null) {
                query.setParameter("id", kecualiId);
            }
            return query.uniqueResult() > 0;
        }
    }

    private void dalamTransaksi(Consumer<Session> aksi) {
        try (Session session = HibernateUtil.open()) {
            Transaction tx = session.beginTransaction();
            try {
                aksi.accept(session);
                tx.commit();
            } catch (RuntimeException e) {
                tx.rollback();
                throw e;
            }
        }
    }
}
