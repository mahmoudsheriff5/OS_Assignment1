import java.util.LinkedList;
import java.util.Queue;

public class WaitingRoom {
    private final Semaphore empty;
    private final Semaphore full;
    private final Semaphore lock;
    private final Queue<Integer> q;
    private final int cap;

    public WaitingRoom(int size) {
        this.cap = size;
        this.empty = new Semaphore(size);
        this.full = new Semaphore(0);
        this.lock = new Semaphore(1);
        this.q = new LinkedList<>();
    }

    public boolean isfull() {
        lock.customWait();
        boolean fullStatus = (q.size() >= cap);
        lock.signal();
        return fullStatus;
    }

    public void add(int id) {
        //non blocking check to see if a seat is available immediately
        boolean gotSeatImmediately = empty.timedWait(0);

        if (!gotSeatImmediately) {
            //room is full, patient waits outside
            synchronized (System.out) {
                System.out.println("The waiting room is full.");
                System.out.println("P" + id + " is waiting outside for an available seat.");
            }
            //block until a seat becomes available
            empty.customWait();
        }

        lock.customWait();
        q.add(id);
        System.out.println("P" + id + " entered the waiting room.");
        lock.signal();
        full.signal();
    }

    public int get() {
        full.customWait();
        lock.customWait();

        int id = q.poll();

        lock.signal();
        empty.signal();

        return id;
    }
}
