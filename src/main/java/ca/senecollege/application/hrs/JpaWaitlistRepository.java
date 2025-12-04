package ca.senecollege.application.hrs;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class JpaWaitlistRepository {

    public WaitlistEntry save(WaitlistEntry entry) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (entry.getId() == null) {
                em.persist(entry);
            } else {
                entry = em.merge(entry);
            }
            em.getTransaction().commit();
            return entry;
        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            WaitlistEntry entry = em.find(WaitlistEntry.class, id);
            if (entry != null) {
                em.getTransaction().begin();
                em.remove(entry);
                em.getTransaction().commit();
            }
        } finally {
            em.close();
        }
    }

    public WaitlistEntry findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(WaitlistEntry.class, id);
        } finally {
            em.close();
        }
    }

    public List<WaitlistEntry> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<WaitlistEntry> q = em.createQuery(
                    "SELECT w FROM WaitlistEntry w ORDER BY w.id DESC",
                    WaitlistEntry.class
            );
            return q.getResultList();
        } finally {
            em.close();
        }
    }

    /*public List<WaitlistEntry> findByRoomType(RoomType type) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            TypedQuery<WaitlistEntry> q = em.createQuery(
                    "SELECT w FROM WaitlistEntry w WHERE w.roomType = :rt ORDER BY w.id ASC",
                    WaitlistEntry.class
            );
            q.setParameter("rt", type);
            return q.getResultList();
        } finally {
            em.close();
        }
    }*/

    public List<WaitlistEntry> findByRoomType(RoomType roomType) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT w FROM WaitlistEntry w WHERE w.roomType = :roomType",
                            WaitlistEntry.class)
                    .setParameter("roomType", roomType)
                    .getResultList();
        } finally {
            em.close();
        }
    }


}
