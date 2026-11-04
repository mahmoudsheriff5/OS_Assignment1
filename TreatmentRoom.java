public class TreatmentRoom {
    private final Semaphore rooms;

    public TreatmentRoom() {
        //only two treatment rooms exist in the department
        rooms = new Semaphore(2); 
    }

    public boolean take(long time) {
        return rooms.timedWait(time);
    }

    public void free() {
        rooms.signal();
    }
}
