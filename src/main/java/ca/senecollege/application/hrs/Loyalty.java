package ca.senecollege.application.hrs;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "loyalty")
public class Loyalty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Guest info (unique per guest)
    @Column(nullable = false)
    private String guestName;

    @Column(nullable = false, unique = true)
    private String phone;

    // Points
    @Column(nullable = false)
    private int totalPoints = 0;

    @Column
    private LocalDate lastActivityDate;

    public Loyalty() {}

    public Loyalty(String guestName, String phone) {
        this.guestName = guestName;
        this.phone = phone;
        this.totalPoints = 0;
        this.lastActivityDate = LocalDate.now();
    }

    // ================= Getters/Setters =================

    public Long getId() { return id; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }

    public LocalDate getLastActivityDate() { return lastActivityDate; }
    public void setLastActivityDate(LocalDate lastActivityDate) { this.lastActivityDate = lastActivityDate; }

    // ================= Business Methods =================

    public void addPoints(int points) {
        this.totalPoints += points;
        this.lastActivityDate = LocalDate.now();
    }

    public boolean redeemPoints(int points) {
        if (this.totalPoints >= points) {
            this.totalPoints -= points;
            this.lastActivityDate = LocalDate.now();
            return true;
        }
        return false;
    }
}
