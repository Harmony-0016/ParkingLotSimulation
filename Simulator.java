/**
 * @author Mehrdad Sabetzadeh, University of Ottawa
 */
public class Simulator {

    public static final int PLATE_NUM_LENGTH = 3;
    public static final int NUM_SECONDS_IN_1H = 3600;
    public static final int MAX_PARKING_DURATION = 8 * NUM_SECONDS_IN_1H;
    public static final int SIMULATION_DURATION = 24 * NUM_SECONDS_IN_1H;

    public static final TriangularDistribution departurePDF =
        new TriangularDistribution(
            0,
            MAX_PARKING_DURATION / 2,
            MAX_PARKING_DURATION
        );

    private Rational probabilityOfArrivalPerSec;
    private int clock;
    private int steps;
    private ParkingLot lot;
    private Queue<Spot> incomingQueue;
    private Queue<Spot> outgoingQueue;

    public Simulator(ParkingLot lot, int perHourArrivalRate, int steps) {
        this.lot = lot;
        this.steps = steps;
        this.incomingQueue = new LinkedQueue<Spot>();
        this.outgoingQueue = new LinkedQueue<Spot>();
        this.clock = 0;
        this.probabilityOfArrivalPerSec = new Rational(
            perHourArrivalRate,
            3600
        );
    }

    public void simulate() {
        this.clock = 0;

        while (clock < steps) {
            //Handle incoming arrivals
            boolean shouldCarArrive = RandomGenerator.eventOccurred(
                probabilityOfArrivalPerSec
            );

            //Create a new spot with it's liscense plate
            if (shouldCarArrive) {
                Spot newSpot = new Spot(
                    new Car(RandomGenerator.generateRandomString(6)),
                    clock
                );
                //Put it into the entrance queue
                incomingQueue.enqueue(newSpot);
            }

            //Check parked cars
            for (int i = lot.getOccupancy() - 1; i >= 0; i--) {
                Spot currentSpot = lot.getSpotAt(i);

                //If the spot is empty, continue
                if (currentSpot == null || currentSpot.getCar() == null) {
                    //Skip empty spots
                    continue;
                }

                //Get the duration the car was there
                int duration = clock - currentSpot.getTimestamp();

                //If they're parked past the max duration
                if (duration == MAX_PARKING_DURATION) {
                    lot.remove(i); //Kick them out
                    outgoingQueue.enqueue(currentSpot); //Put into the exit queue
                } else if (duration < MAX_PARKING_DURATION) {
                    //Random choice of leaving
                    boolean shouldCarLeave = RandomGenerator.eventOccurred(
                        departurePDF.pdf(duration)
                    );

                    if (shouldCarLeave) {
                        //If leaving, queue into the exit queue
                        lot.remove(i);
                        outgoingQueue.enqueue(currentSpot);
                    }
                }
            }

            //Process the incoming queue
            while (!incomingQueue.isEmpty()) {
                //When the queue isnt empty
                //Look at the first spot of the queue
                Spot frontSpot = incomingQueue.peek();

                //Try to park
                if (lot.attemptParking(frontSpot.getCar(), clock)) {
                    incomingQueue.dequeue();
                } else {
                    //Break out of the while loop. There is no space in the parking lot
                    break;
                }
            }

            //Process the outgoing queue
            while (!outgoingQueue.isEmpty()) {
                //Get rid of the whole outgoing queue
                outgoingQueue.dequeue();
            }

            clock++;
        }
    }

    //Gets the incoming queue size
    public int getIncomingQueueSize() {
        return incomingQueue.size();
    }
}
