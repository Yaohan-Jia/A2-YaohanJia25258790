/**
 * A show, such as a live performance. It is an attraction, so it shares the
 * identifier, the waiting line and the visit history with a ride.
 *
 * Two things make it different. Its cycle rule is the opposite of a ride's: the
 * performance goes ahead even when nobody is waiting, because the cast is on
 * stage either way. And it is never inspected, because a show is staged rather
 * than operated, which is why this class does not implement Inspectable.
 */
public class Show extends Attraction {

    /**
     * Creates a show. It is ready to perform straight away, there is no open or
     * closed state to set.
     *
     * @param identifier    letters-and-digits ID, unique across the park
     * @param name          the show's name
     * @param seatsPerCycle how many visitors may attend one performance
     */
    public Show(String identifier, String name, int seatsPerCycle) {
        super(identifier, name, seatsPerCycle);
    }

    /** Returns the kind of attraction, as it is written to storage. */
    @Override
    public String getKind() {
        return "Show";
    }

    /**
     * Runs one performance.
     *
     * Only one thing stops a show: no operator. An empty house is not a reason
     * to refuse, and the performance still counts as a cycle, because the show
     * has already happened by then. That is the whole difference from Ride.
     */
    @Override
    public void runCycle() {
        if (!hasOperator()) {
            System.out.println("[" + getIdentifier() + "] performance cancelled: no operator is assigned.");
            return;
        }

        // With nobody waiting this is 0, which is allowed here.
        int seats = Math.min(getSeatsPerCycle(), getWaitingCount());
        if (seats == 0) {
            System.out.println("[" + getIdentifier() + "] " + getOperator().getName()
                    + " performs to an empty house; the cycle still counts.");
        } else {
            System.out.println("[" + getIdentifier() + "] " + getOperator().getName()
                    + " starts a performance for " + seats + " of " + getWaitingCount() + " waiting.");
        }

        // Same as a ride: the visitors at the front of the line are served and
        // written into the history.
        for (int i = 0; i < seats; i++) {
            Visitor visitor = removeNextVisitor();
            if (visitor != null) {
                recordVisit(visitor);
            }
        }
        completeCycle(seats);
    }
}