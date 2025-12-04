package ca.senecollege.application.hrs.waitlist;

import ca.senecollege.application.hrs.RoomType;

public class WaitlistEntry {
    private final String guestName;
    private final String phone;
    private final RoomType type;

    public WaitlistEntry(String guestName, String phone, RoomType type) {
        this.guestName = guestName;
        this.phone = phone;
        this.type = type;
    }

    public String getGuestName() { return guestName; }
    public String getPhone() { return phone; }
    public RoomType getRoomType() { return type; }
}
