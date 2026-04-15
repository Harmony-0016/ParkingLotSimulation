public class CapacityOptimizer {

    private static final int NUM_RUNS = 10;

    private static final double THRESHOLD = 5.0d;

    public static int getOptimalNumberOfSpots(int hourlyRate) {
        int n = 1;
        while (true) {
            System.out.println("=== Setting lot capactiy to : " + n + "===");
            long startTime, endTime;
            int totalQueueSize = 0;
            for (int i = 0; i < NUM_RUNS; i++) {
                startTime = System.nanoTime();
                ParkingLot lot = new ParkingLot(n);
                Simulator sim = new Simulator(
                    lot,
                    hourlyRate,
                    Simulator.SIMULATION_DURATION
                );
                sim.simulate();
                totalQueueSize += sim.getIncomingQueueSize();
                endTime = System.nanoTime();
                long duration = endTime - startTime;
                System.out.println(
                    "Simluation run " +
                        (i + 1) +
                        " (" +
                        duration / 1000000 +
                        "ms)" +
                        "; Queue length at the end of the simulation run: " +
                        sim.getIncomingQueueSize()
                );
            }
            double avgQueueSize = (double) totalQueueSize / NUM_RUNS;
            if (avgQueueSize > THRESHOLD) {
                n++;
            } else {
                return n;
            }
        }
    }

    public static void main(String args[]) {
        StudentInfo.display();

        long mainStart = System.currentTimeMillis();

        if (args.length < 1) {
            System.out.println(
                "Usage: java CapacityOptimizer <hourly rate of arrival>"
            );
            System.out.println("Example: java CapacityOptimizer 11");
            return;
        }

        if (!args[0].matches("\\d+")) {
            System.out.println(
                "The hourly rate of arrival should be a positive integer!"
            );
            return;
        }

        int hourlyRate = Integer.parseInt(args[0]);

        int lotSize = getOptimalNumberOfSpots(hourlyRate);

        System.out.println();
        System.out.println("SIMULATION IS COMPLETE!");
        System.out.println(
            "The smallest number of parking spots required: " + lotSize
        );

        long mainEnd = System.currentTimeMillis();

        System.out.println(
            "Total execution time: " +
                ((mainEnd - mainStart) / 1000f) +
                " seconds"
        );
    }
}
