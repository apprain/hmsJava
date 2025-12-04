package ca.senecollege.application.hrs;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public class JpaGuestRepository {

    public Guest save(Guest guest) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(guest);
            em.getTransaction().commit();
            return guest;
        } finally {
            em.close();
        }
    }

    public Guest update(Guest guest) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Guest merged = em.merge(guest);
            em.getTransaction().commit();
            return merged;
        } finally {
            em.close();
        }
    }

    public List<Guest> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT g FROM Guest g", Guest.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Optional<Guest> findByPhone(String phone) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<Guest> q = em.createQuery(
                    "SELECT g FROM Guest g WHERE g.phone = :ph", Guest.class);
            q.setParameter("ph", phone);

            List<Guest> list = q.getResultList();
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
        } finally {
            em.close();
        }
    }
}
