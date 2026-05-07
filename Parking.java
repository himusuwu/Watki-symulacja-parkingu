import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

public class Parking {
    private final int LEVELS;
    private final int SPOTS_PER_LEVEL;
    private final int TOTAL_CAPACITY;

    private final Semaphore semaphore;
    private final AtomicInteger[] spotsOccupiedPerLevel;
    private final AtomicInteger totalOccupied;
    private final Object displayLock;
    private final AtomicInteger totalCarsServed;
    private final long simulationStartTime;

    public Parking() {
        this.LEVELS = 3;
        this.SPOTS_PER_LEVEL = 5;
        this.TOTAL_CAPACITY = this.LEVELS * this.SPOTS_PER_LEVEL;

        this.semaphore = new Semaphore(this.TOTAL_CAPACITY, true);

        this.spotsOccupiedPerLevel = new AtomicInteger[this.LEVELS];

        for (int i = 0; i < this.LEVELS; i++) {
            this.spotsOccupiedPerLevel[i] = new AtomicInteger(0);
        }

        this.totalOccupied = new AtomicInteger(0);
        this.totalCarsServed = new AtomicInteger(0);
        this.displayLock = new Object();
        this.simulationStartTime = System.currentTimeMillis();
    }

    public int enter(String carNumber) throws InterruptedException {
        IO.println(carNumber + " is waiting for a spot...");
        semaphore.acquire();

        int level = findFreeLevel();

        synchronized (displayLock) {
            spotsOccupiedPerLevel[level].incrementAndGet();
            totalOccupied.incrementAndGet();
            totalCarsServed.incrementAndGet();

            IO.println("[+]" + carNumber + " parked on level " + (level + 1) + ".");
            displayStatus();
        }

        return level;
    }

    public void exit(String carNumber, int level) {
        synchronized (displayLock) {
            spotsOccupiedPerLevel[level].decrementAndGet();
            totalOccupied.decrementAndGet();
            semaphore.release();

            IO.println("[-]" + carNumber + " left from level " + (level + 1) + ".");
            displayStatus();
        }
    }

    private int findFreeLevel() {
        for (int i = 0; i < LEVELS; i++) {
            if (spotsOccupiedPerLevel[i].get() < SPOTS_PER_LEVEL) {
                return i;
            }
        }

        return 0;
    }

    private void displayStatus() {
        IO.println("┌───────────────────────┐");
        IO.println("│    PARKING STATUS     │");
        IO.println("├───────────────────────┤");

        for (int i = 0; i < LEVELS; i++) {
            int occupied = spotsOccupiedPerLevel[i].get();
            IO.print("│ Level " + (i + 1) + ": [");

            for (int j = 0; j < SPOTS_PER_LEVEL; j++) {
                if (j < occupied) {
                    IO.print("X");
                } else {
                    IO.print("_");
                }
            }

            IO.println("] " + occupied + "/" + SPOTS_PER_LEVEL + "  │");
        }

        IO.println("├───────────────────────┤");
        IO.println("│ Total Occupied: " + totalOccupied.get() + "/" + TOTAL_CAPACITY + "  │");
        IO.println("└───────────────────────┘");
        IO.println();
    }

    public void displayStatistics() {
        long simulationTime = System.currentTimeMillis() - simulationStartTime;

        IO.println("┌────────────────────────────────────────┐");
        IO.println("│     SIMULATION STATISTICS              │");
        IO.println("├────────────────────────────────────────┤");
        IO.println("│ Simulation Time: " + (simulationTime / 1000.0) + " seconds         │");
        IO.println("│ Total Cars Served: " + totalCarsServed.get() + "                  │");
        IO.println("│ Available Spots: " + semaphore.availablePermits() + "/" + TOTAL_CAPACITY + "                 │");
        IO.println("└────────────────────────────────────────┘");
    }
}
