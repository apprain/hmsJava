package ca.senecollege.application.hrs.billing;

public class InvoiceData {

    private Long reservationId;
    private String guestName;
    private double roomCharges;
    private double addonTotal;
    private double tax;
    private double total;
    private double paid;
    private double balance;

    public InvoiceData(Long reservationId, String guestName,
                       double roomCharges, double addonTotal, double tax,
                       double total, double paid, double balance) {

        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomCharges = roomCharges;
        this.addonTotal = addonTotal;
        this.tax = tax;
        this.total = total;
        this.paid = paid;
        this.balance = balance;
    }

    // Getters
    public Long getReservationId() { return reservationId; }
    public String getGuestName() { return guestName; }
    public double getRoomCharges() { return roomCharges; }
    public double getAddonTotal() { return addonTotal; }
    public double getTax() { return tax; }
    public double getTotal() { return total; }
    public double getPaid() { return paid; }
    public double getBalance() { return balance; }
}
