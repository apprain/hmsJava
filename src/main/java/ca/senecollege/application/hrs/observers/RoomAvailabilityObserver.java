package ca.senecollege.application.hrs.observers;

import ca.senecollege.application.hrs.RoomType;

public interface RoomAvailabilityObserver {
    void onRoomAvailable(RoomType type);
}
