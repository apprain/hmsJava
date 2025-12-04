package ca.senecollege.application.hrs.waitlist;

import ca.senecollege.application.hrs.RoomType;

import java.util.*;

public class WaitlistService {

    private final Map<RoomType, Queue<WaitlistEntry>> waitlists = new HashMap<>();

    public WaitlistService() {
        for (RoomType type : RoomType.values()) {
            waitlists.put(type, new LinkedList<>());
        }
    }

    public void addToWaitlist(String name, String phone, RoomType type) {
        waitlists.get(type).add(new WaitlistEntry(name, phone, type));
    }

    public Optional<WaitlistEntry> popNext(RoomType type) {
        Queue<WaitlistEntry> q = waitlists.get(type);
        if (q.isEmpty()) return Optional.empty();
        return Optional.of(q.poll());
    }
}
