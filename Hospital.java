import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;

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

        
        List<Thread> doctorThreads = new ArrayList<>();
        for (int i = 1; i <= numDoctors; i++) {
            Doctor doctor = new Doctor(i, waitingRoom, treatmentRoom); 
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

       
        for (Thread patThread : patientThreads) {
            try {
                patThread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        
        try {
           
            Thread.sleep(15000); 
            
            // Temporarily suppress console output to hide "P-1 entered..." prints
            PrintStream originalOut = System.out;
            System.setOut(new PrintStream(new OutputStream() {
                public void write(int b) {
                    // Do nothing
                }
            }));

            // Send signal to doctors
            for (int i = 0; i < numDoctors; i++) {
                waitingRoom.add(-1);
            }
            
            // Restore console output
            System.setOut(originalOut);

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