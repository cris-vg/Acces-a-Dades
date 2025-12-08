package Model;


import com.dam.cris.Trabajador;
import jakarta.persistence.NoResultException;
import org.hibernate.Session;
import org.hibernate.Transaction;



import java.util.List;

public class TrabajadorModel{

    public void save(Trabajador t) {
        Transaction tx = null;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            tx = s.beginTransaction();
            s.saveOrUpdate(t);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    public Trabajador findById(Long id) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.get(Trabajador.class, id);
        }
    }

    public Trabajador findByTarjeta(String tarjeta) {
     /*   tarjeta = tarjeta.trim();
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            List<Trabajador> resultados = s.createNativeQuery(
                            "SELECT * FROM trabajador WHERE tarjeta = :tar", Trabajador.class)
                    .setParameter("tar", tarjeta)
                    .getResultList();

            if (resultados.isEmpty()) return null;
            return resultados.get(0);
        }*/
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String sql = "SELECT * FROM trabajador WHERE tarjeta = :tar";
            Trabajador t = (Trabajador) session.createNativeQuery(sql, Trabajador.class)
                    .setParameter("tar", tarjeta)
                    .uniqueResult();
            return t;
        }
    }

    public List<Trabajador> findAll() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("from Trabajador", Trabajador.class).list();
        }
    }

    public void delete(Trabajador t) {
        Transaction tx = null;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            tx = s.beginTransaction();
            s.delete(t);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }
}
