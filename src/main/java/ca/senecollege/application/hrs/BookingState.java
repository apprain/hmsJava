package ca.senecollege.application.hrs;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.Set;

/**
 * Holds the in-progress booking state for the kiosk flow.
 */
public class BookingState {

    private int adults;
    private int children;
    private LocalDate checkIn;
    private LocalDate checkOut;

    private String guestName;
    private String email;
    private String phone;
    private String idType;
    private String idNumber;
    private String address;
    private String city;
    private String country;
    private String postalCode;

    private RoomType roomType;
    private final Set<AddOnType> addOns = EnumSet.noneOf(AddOnType.class);

    public int getAdults() {
        return adults;
    }

    public void setAdults(int adults) {
        this.adults = adults;
    }

    public int getChildren() {
        return children;
    }

    public void setChildren(int children) {
        this.children = children;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(LocalDate checkIn) {
        this.checkIn = checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(LocalDate checkOut) {
        this.checkOut = checkOut;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public void setIdNumber(String idNumber) {
        this.idNumber = idNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public Set<AddOnType> getAddOns() {
        return addOns;
    }

    public long getNights() {
        if (checkIn == null || checkOut == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public double computeBaseRoomTotal() {
        if (roomType == null) {
            return 0.0;
        }
        long nights = getNights();
        return nights <= 0 ? 0.0 : nights * roomType.getBasePricePerNight();
    }

    public double computeAddOnTotal() {
        return addOns.stream().mapToDouble(AddOnType::getPrice).sum();
    }

    public double computeGrandTotal() {
        return computeBaseRoomTotal() + computeAddOnTotal();
    }

    private int guestCount;

    public int getGuestCount() {
        return guestCount;
    }

    public void setGuestCount(int guestCount) {
        this.guestCount = guestCount;
    }

    public void resetAll() {
        guestCount = 1;
        checkIn = null;
        checkOut = null;
        roomType = null;

        guestName = null;
        email = null;
        phone = null;

        address = null;
        city = null;
        country = null;
        postalCode = null;

        addOns.clear();
    }

}