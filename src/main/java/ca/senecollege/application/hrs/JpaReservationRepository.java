package ca.senecollege.application.hrs;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class JpaReservationRepository {

    public Reservation save(Reservation reservation) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(reservation);
            em.getTransaction().commit();
            return reservation;
        } finally {
            em.close();
        }
    }

    public Reservation update(Reservation reservation) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Reservation merged = em.merge(reservation);
            em.getTransaction().commit();
            return merged;
        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Reservation r = em.find(Reservation.class, id);
            if (r == null) return;

            em.getTransaction().begin();
            em.remove(r);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public Reservation findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(Reservation.class, id);
        } finally {
            em.close();
        }
    }

    public List<Reservation> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Reservation> query =
                    em.createQuery("SELECT r FROM Reservation r", Reservation.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
}
