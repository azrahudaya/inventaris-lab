package id.ac.gunadarma.nicky.inventaris.config;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Satu SessionFactory untuk seluruh aplikasi. Pilihan database diambil dari
 * properti sistem {@code -Ddb=mysql} atau {@code -Ddb=test}; default H2 file.
 */
public final class HibernateUtil {

    private static final SessionFactory FACTORY = buildSessionFactory();

    private HibernateUtil() {
    }

    private static SessionFactory buildSessionFactory() {
        String engine = engine();
        String resource = switch (engine) {
            case "mysql" -> "hibernate-mysql.cfg.xml";
            case "test" -> "hibernate-test.cfg.xml";
            default -> "hibernate.cfg.xml";
        };
        try {
            return new Configuration().configure(resource).buildSessionFactory();
        } catch (Throwable t) {
            throw new ExceptionInInitializerError(t);
        }
    }

    public static Session open() {
        return FACTORY.openSession();
    }

    public static SessionFactory factory() {
        return FACTORY;
    }

    public static String engine() {
        return System.getProperty("db", "h2").toLowerCase();
    }

    public static void shutdown() {
        FACTORY.close();
    }
}
