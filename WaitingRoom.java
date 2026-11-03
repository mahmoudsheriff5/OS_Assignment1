import java.util.LinkedList;
import java.util.Queue;

public class WaitingRoom {
    private Semaphore empty;
    private Semaphore full;
    private Semaphore lock;
    private Queue<Integer> q;
    private int cap;

    public WaitingRoom(int size) {
        cap = size;
        empty = new Semaphore(size);
        full = new Semaphore(0);
        lock = new Semaphore(1);
        q = new LinkedList<>();
    }

    public boolean isfull() {
        return q.size() >= cap;
    }

    public void add(int id) {
        if (isfull()) {
            System.out.println("The waiting room is full.");
            System.out.println("P" + id + " is waiting outside for an available seat.");
        }
        
        empty.customWait(); 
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