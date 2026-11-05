import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.CountDownLatch;

public class Doctor implements Runnable {

    private int id;
    private WaitingRoom waitingRoom;
    private TreatmentRoom treatmentRoom;
    private CountDownLatch latch;

    private static final long ROOM_TIMEOUT = 3000;

    public Doctor(int id, WaitingRoom waitingRoom,
                  TreatmentRoom treatmentRoom, CountDownLatch latch) {

        this.id = id;
        this.waitingRoom = waitingRoom;
        this.treatmentRoom = treatmentRoom;
        this.latch = latch;
    }

    @Override
    public void run() {

        while (true) {

            // 1. Wait until a patient becomes available
            int patientId = waitingRoom.get();

            // Special value indicating that the simulation is finished
            if (patientId == -1) {
                break;
            }

            System.out.println(
                "Doctor " + id + " is assigned to P" + patientId + "."
            );

            System.out.println(
                "Doctor " + id + " is trying to acquire a treatment room."
            );

            // 2. Try to acquire a treatment room within 3 seconds
            boolean acquired = treatmentRoom.take(ROOM_TIMEOUT);

            if (acquired) {

                System.out.println(
                    "Doctor " + id + " acquired a treatment room."
                );

                System.out.println(
                    "Doctor " + id + " begins treating P" + patientId + "."
                );

                // 3. Simulate treatment
                try {

                    int treatmentTime =
                        ThreadLocalRandom.current().nextInt(2000, 5001);

                    Thread.sleep(treatmentTime);

                    System.out.println(
                        "Doctor " + id + " finished treating P" + patientId + "."
                    );

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                } finally {

                    // 4. Always release the treatment room
                    treatmentRoom.free();

                    System.out.println(
                        "Doctor " + id + " released the treatment room."
                    );
                }

                System.out.println(
                    "Doctor " + id + " is now available."
                );

                System.out.println(
                    "P" + patientId + " left."
                );

                latch.countDown();

            } else {

                // 5. Treatment room was not acquired within 3 seconds

                System.out.println(
                    "Doctor " + id + " could not acquire a treatment room."
                );

                System.out.println(
                    "Doctor " + id + " is sending P" + patientId +
                    " back to the waiting room."
                );

                waitingRoom.add(patientId);

                System.out.println(
                    "Doctor " + id + " is now available."
                );
            }
        }
    }
}
