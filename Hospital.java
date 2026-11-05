import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class Hospital {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Waiting room capacity: ");
        int waitingCapacity = scanner.nextInt();

        System.out.print("Number of doctors: ");
        int numDoctors = scanner.nextInt();

        System.out.print("Number of patients: ");
        int numPatients = scanner.nextInt();
        scanner.close();

        System.out.print("Patients arriving: ");
        for (int i = 1; i <= numPatients; i++) {
            System.out.print("P" + i + (i == numPatients ? "\n" : " "));
        }

        WaitingRoom waitingRoom = new WaitingRoom(waitingCapacity);
        TreatmentRoom treatmentRoom = new TreatmentRoom();

        CountDownLatch latch = new CountDownLatch(numPatients);

        List<Thread> doctorThreads = new ArrayList<>();
        for (int i = 1; i <= numDoctors; i++) {
            Doctor doctor = new Doctor(i, waitingRoom, treatmentRoom, latch); 
            Thread docThread = new Thread(doctor);
            doctorThreads.add(docThread);
            docThread.start();
        }

        // 4. Create and start Patient threads
        List<Thread> patientThreads = new ArrayList<>();
        for (int i = 1; i <= numPatients; i++) {
            Patient patient = new Patient(i, waitingRoom); 
            Thread patThread = new Thread(patient);
            patientThreads.add(patThread);
            patThread.start();
        }

        try {
            // Wait until all patients have finished treatment
            latch.await();

            // Send stop signal to doctors
            for (int i = 0; i < numDoctors; i++) {
                waitingRoom.add(-1);
            }

            for (Thread docThread : doctorThreads) {
                docThread.join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("All patients have been treated.");
        System.out.println("Simulation completed.");
    }
}
