package ca.senecollege.application.hrs.billing;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
@Entity
@Table(name = "payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long reservationId;
    private double amount;
    private PaymentMethod method;
    private String notes;
    private LocalDateTime timestamp = LocalDateTime.now();
    public Payment(){}
    public Payment(Long reservationId, double amount, PaymentMethod method, String notes) {
        this.reservationId = reservationId;
        this.amount = amount;
        this.method = method;
        this.notes = notes;
    }



    public String getDate() {
        if (timestamp == null) return "";
        return timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }


    // getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getReservationId() { return reservationId; }
    public double getAmount() { return amount; }
    public PaymentMethod getMethod() { return method; }
    public String getNotes() { return notes; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
