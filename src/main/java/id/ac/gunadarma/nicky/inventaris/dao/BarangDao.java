package id.ac.gunadarma.nicky.inventaris.dao;

import id.ac.gunadarma.nicky.inventaris.config.HibernateUtil;
import id.ac.gunadarma.nicky.inventaris.model.Barang;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;
import java.util.function.Consumer;

public class BarangDao {

    public List<Barang> cari(String kataKunci, Long kategoriId) {
        try (Session session = HibernateUtil.open()) {
            boolean adaKataKunci = kataKunci != null && !kataKunci.isBlank();
            StringBuilder hql = new StringBuilder(
                    "select b from Barang b join fetch b.kategori where 1 = 1");
            if (adaKataKunci) {
                hql.append(" and (lower(b.kode) like :kw or lower(b.nama) like :kw)");
            }
            if (kategoriId != null) {
                hql.append(" and b.kategori.id = :kategori");
            }
            hql.append(" order by b.kode");

            Query<Barang> query = session.createQuery(hql.toString(), Barang.class);
            if (adaKataKunci) {
                query.setParameter("kw", "%" + kataKunci.trim().toLowerCase() + "%");
            }
            if (kategoriId != null) {
                query.setParameter("kategori", kategoriId);
            }
            return query.getResultList();
        }
    }

    public Barang cariId(Long id) {
        try (Session session = HibernateUtil.open()) {
            return session.createQuery(
                            "select b from Barang b join fetch b.kategori where b.id = :id", Barang.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }

    public void simpan(Barang barang) {
        dalamTransaksi(session -> session.persist(barang));
    }

    public void ubah(Barang barang) {
        dalamTransaksi(session -> session.merge(barang));
    }

    public void hapus(Long id) {
        dalamTransaksi(session -> {
            Barang barang = session.get(Barang.class, id);
            if (barang != null) {
                session.remove(barang);
            }
        });
    }

    public boolean kodeDipakai(String kode, Long kecualiId) {
        try (Session session = HibernateUtil.open()) {
            String hql = kecualiId == null
                    ? "select count(b) from Barang b where lower(b.kode) = :kode"
                    : "select count(b) from Barang b where lower(b.kode) = :kode and b.id <> :id";
            Query<Long> query = session.createQuery(hql, Long.class)
                    .setParameter("kode", kode.trim().toLowerCase());
            if (kecualiId != null) {
                query.setParameter("id", kecualiId);
            }
            return query.uniqueResult() > 0;
        }
    }

    public long jumlah() {
        try (Session session = HibernateUtil.open()) {
            return session.createQuery("select count(b) from Barang b", Long.class).uniqueResult();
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
