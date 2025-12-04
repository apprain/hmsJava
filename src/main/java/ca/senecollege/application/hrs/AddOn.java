package ca.senecollege.application.hrs;

import jakarta.persistence.*;

@Entity
@Table(name = "reservation_addons")
public class AddOn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many add-ons belong to one reservation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    // The type of add-on (WiFi, Breakfast, etc.)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AddOnType type;

    // Price of this add-on at the time of booking
    @Column(nullable = false)
    private double price;

    // ------------------------------------------------------
    // Constructors
    // ------------------------------------------------------
    public AddOn() {}

    public AddOn(Reservation reservation, AddOnType type, double price) {
        this.reservation = reservation;
        this.type = type;
        this.price = price;
    }

    // ------------------------------------------------------
    // Getters & Setters
    // ------------------------------------------------------
    public Long getId() {
        return id;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }

    public AddOnType getType() {
        return type;
    }

    public void setType(AddOnType type) {
        this.type = type;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

}
