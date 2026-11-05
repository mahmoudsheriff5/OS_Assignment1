public class Semaphore 
{
    private int value;

    public Semaphore(int initialValue) 
    {
        this.value = initialValue;
    }

    public synchronized void customWait() 
    {
        boolean interrupted = false;
        while (value == 0) 
        {
            try 
            {
                wait(); 
            } 
            catch (InterruptedException e) 
            {
                interrupted = true;
            }
        }
        value--; 
        if (interrupted) 
        {
            Thread.currentThread().interrupt();
        }
    }

    public synchronized void signal() 
    {
        value++; 
        notify(); 
    }

    public synchronized boolean timedWait(long timeoutMillis) 
    {
        long startTime = System.currentTimeMillis();
        long timeRemaining = timeoutMillis;
        boolean interrupted = false;

        while (value == 0) 
        {
            if (timeRemaining <= 0) 
            {
                if (interrupted) 
                {
                    Thread.currentThread().interrupt();
                }
                return false; 
            }
            
            try 
            {
                wait(timeRemaining); 
            } 
            catch (InterruptedException e) 
            {
                interrupted = true;
            }
            
            timeRemaining = timeoutMillis - (System.currentTimeMillis() - startTime);
        }
        
        value--; 
        if (interrupted) 
        {
            Thread.currentThread().interrupt();
        }
        return true; 
    }

    // Built-in testing method to verify logic before giving to Person 2
    public static void main(String[] args) {
        Semaphore sem = new Semaphore(0); // Start with 0 resources

        System.out.println("Test 1: Testing timedWait for 2000ms...");
        boolean acquired = sem.timedWait(2000);
        System.out.println("Did we get the room? " + acquired); // Should print false

        System.out.println("\nTest 2: Adding a resource and testing standard wait...");
        sem.signal(); // Add 1 resource
        sem.customWait(); // Should instantly grab it without waiting
        System.out.println("Resource grabbed successfully!");
    }
}
