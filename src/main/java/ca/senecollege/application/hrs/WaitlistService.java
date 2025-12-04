package ca.senecollege.application.hrs;

import ca.senecollege.application.hrs.JpaWaitlistRepository;
import java.util.List;


public class WaitlistService {

    private final JpaWaitlistRepository repo = new JpaWaitlistRepository();


    // Save or update an entry
    public WaitlistEntry save(WaitlistEntry entry) {
        return repo.save(entry);
    }

    // Delete by ID
    public void delete(Long id) {
        repo.delete(id);
    }

    // Get all entries
    public List<WaitlistEntry> findAll() {
        return repo.findAll();
    }

    // Get a single entry
    public WaitlistEntry findById(Long id) {
        return repo.findById(id);
    }

    public boolean hasWaiting(RoomType type) {
        return !repo.findByRoomType(type).isEmpty();
    }

    public WaitlistEntry popNext(RoomType type) {
        List<WaitlistEntry> list = repo.findByRoomType(type);
        if (list.isEmpty()) return null;

        // First-come-first-served
        WaitlistEntry first = list.get(0);
        repo.delete(first.getId());
        return first;
    }

}
