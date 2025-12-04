package ca.senecollege.application.hrs.observers;

import ca.senecollege.application.hrs.RoomType;
import java.util.ArrayList;
import java.util.List;

public class AvailabilityPublisher {

    private final List<RoomAvailabilityObserver> observers = new ArrayList<>();

    public void subscribe(RoomAvailabilityObserver obs) {
        observers.add(obs);
    }

    public void unsubscribe(RoomAvailabilityObserver obs) {
        observers.remove(obs);
    }

    public void notifyAvailable(RoomType type) {
        for (RoomAvailabilityObserver obs : observers) {
            obs.onRoomAvailable(type);
        }
    }
}
