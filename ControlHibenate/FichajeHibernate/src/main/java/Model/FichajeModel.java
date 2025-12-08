package Model;

import com.dam.cris.Fichaje;
import com.dam.cris.Trabajador;
import org.hibernate.Transaction;
import org.hibernate.Session;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public class FichajeModel {

    public void save(Fichaje f) {
        Transaction tx = null;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            tx = s.beginTransaction();
            s.saveOrUpdate(f);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    public Optional<Fichaje> getUltimoFichaje(Trabajador t) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            List<Fichaje> list = s.createQuery("from Fichaje where trabajador = :t order by timestamp desc", Fichaje.class)
                    .setParameter("t", t)
                    .setMaxResults(1)
                    .list();
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
        }
    }

    public List<Fichaje> getFichajes(Trabajador t, LocalDate desde, LocalDate hasta) {
        LocalDateTime start = desde.atStartOfDay();
        LocalDateTime end = hasta.atTime(LocalTime.MAX);
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("from Fichaje where trabajador = :t and timestamp between :d and :h order by timestamp", Fichaje.class)
                    .setParameter("t", t)
                    .setParameter("d", start)
                    .setParameter("h", end)
                    .list();
        }
    }

    public List<Fichaje> getFichajesMes(int year, int month) {
        LocalDate desde = LocalDate.of(year, month, 1);
        LocalDate hasta = desde.withDayOfMonth(desde.lengthOfMonth());
        return getFichajesAll(desde, hasta);
    }

    public List<Fichaje> getFichajesAll(LocalDate desde, LocalDate hasta) {
        LocalDateTime start = desde.atStartOfDay();
        LocalDateTime end = hasta.atTime(LocalTime.MAX);
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("from Fichaje where timestamp between :d and :h order by timestamp", Fichaje.class)
                    .setParameter("d", start)
                    .setParameter("h", end)
                    .list();
        }
    }

    public List<Fichaje> findAll() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("from Fichaje order by timestamp", Fichaje.class).list();
        }
    }
}
