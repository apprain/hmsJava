package ca.senecollege.application.hrs;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
public class OccupancyReportService {

    public List<Reservation> getOccupancy(LocalDate from, LocalDate to, String roomType) {

        EntityManager em = JpaUtil.getEntityManager();

        try {
            String hql = "SELECT r FROM Reservation r WHERE 1=1";

            if (from != null) hql += " AND r.checkIn >= :from";
            if (to != null) hql += " AND r.checkOut <= :to";

            if (roomType != null && !roomType.equals("ALL")) {
                hql += " AND r.roomType = :room";
            }

            var q = em.createQuery(hql, Reservation.class);

            if (from != null)
                q.setParameter("from", from.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli());

            if (to != null)
                q.setParameter("to", to.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli());

            if (roomType != null && !roomType.equals("ALL"))
                q.setParameter("room", roomType);

            return q.getResultList();

        } finally {
            em.close();
        }
    }

}
