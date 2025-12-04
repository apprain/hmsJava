package ca.senecollege.application.hrs;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Reservation entity for ORM and also used by the admin UI.
 */
@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String guestName;

    private String phone;

    @Enumerated(EnumType.STRING)
    private RoomType roomType;

    private LocalDate checkIn;

    private LocalDate checkOut;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    private double totalAmount;

    public Reservation() {
    }

    public Reservation(Long id, String guestName, String phone,
                       RoomType roomType, LocalDate checkIn, LocalDate checkOut,
                       ReservationStatus status, double totalAmount) {
        this.id = id;
        this.guestName = guestName;
        this.phone = phone;
        this.roomType = roomType;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.status = status;
        this.totalAmount = totalAmount;
    }

    public Long getId() {
        return id;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getPhone() {
        return phone;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public void setCheckIn(LocalDate checkIn) {
        this.checkIn = checkIn;
    }

    public void setCheckOut(LocalDate checkOut) {
        this.checkOut = checkOut;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }


   /* public Guest getGuest() {
       return  new Guest(guestName, phone, "", "");
    }*/
}