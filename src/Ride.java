/**
 * A ride, such as a roller coaster. It is an attraction (so it has an identifier,
 * a waiting line and a visit history) and it can also be inspected, which is why
 * it implements Inspectable as well.
 *
 * The rule for a cycle is stricter than a show's: a ride runs only when it has an
 * operator, it is open, and somebody is actually waiting, because a ride with an
 * empty line has nothing to do.
 */
public class Ride extends Attraction implements Inspectable {

    // Only a ride has these two fields, so they are here and not in Attraction.
    private boolean open;
    private String lastInspection;

    /**
     * Creates a ride. It starts open and has not been inspected yet.
     *
     * @param identifier    letters-and-digits ID, unique across the park
     * @param name          the ride's name
     * @param seatsPerCycle how many riders one cycle takes
     */
    public Ride(String identifier, String name, int seatsPerCycle) {
        // The identifier, name and seat count are checked by Attraction, so
        // there is no need to check them again here.
        super(identifier, name, seatsPerCycle);
        this.open = true;
        this.lastInspection = "Not inspected yet";
    }

    /** Returns the kind of attraction, as it is written to storage. */
    @Override
    public String getKind() {
        return "Ride";
    }

    /**
     * Runs one cycle, or explains why it cannot.
     *
     * The three refusals are checked in this order on purpose: first whether
     * anybody is operating the ride, then whether it is closed for an
     * inspection, and only then whether there is anyone in the line. Each check
     * returns straight away, so the code that actually serves visitors is not
     * pushed further and further to the right.
     */
    @Override
    public void runCycle() {
        if (!hasOperator()) {
            System.out.println("[" + getIdentifier() + "] cycle refused: no operator is assigned.");
            return;
        }
        if (!open) {
            System.out.println("[" + getIdentifier() + "] cycle refused: closed for inspection ("
                    + lastInspection + ").");
            return;
        }
        if (getWaitingCount() == 0) {
            System.out.println("[" + getIdentifier() + "] cycle refused: nobody is waiting.");
            return;
        }

        // Take as many as there are seats, but never more than the people who
        // are actually waiting.
        int seats = Math.min(getSeatsPerCycle(), getWaitingCount());
        System.out.println("[" + getIdentifier() + "] " + getOperator().getName()
                + " starts a cycle for " + seats + " of " + getWaitingCount() + " waiting.");

        // Each visitor leaves the front of the line and goes into the history.
        for (int i = 0; i < seats; i++) {
            Visitor visitor = removeNextVisitor();
            if (visitor != null) {
                recordVisit(visitor);
            }
        }
        // The count of cycles and the park total are updated by Attraction.
        completeCycle(seats);
    }

    /** Whether the ride may be used at the moment. */
    @Override
    public boolean isOpen() {
        return open;
    }

    /**
     * Closes the ride while it is being inspected.
     * Closing something that is already closed is not an error, so it only
     * prints a message.
     */
    @Override
    public void closeForInspection() {
        if (!open) {
            System.out.println("[" + getIdentifier() + "] is already closed for inspection.");
            return;
        }
        open = false;
        System.out.println("[" + getIdentifier() + "] closed to visitors for inspection.");
    }

    /**
     * Records the result of an inspection.
     *
     * @param outcome what the inspection found
     * @throws IllegalArgumentException if the outcome is empty
     */
    @Override
    public void recordInspection(String outcome) {
        if (outcome == null || outcome.trim().isEmpty()) {
            throw new IllegalArgumentException("An inspection must record an outcome.");
        }
        this.lastInspection = outcome.trim();
        System.out.println("[" + getIdentifier() + "] inspection recorded: " + lastInspection);
    }

    /**
     * Puts the ride back into service after an inspection.
     * If it was never closed there is nothing to reopen, so it says so instead
     * of quietly doing nothing.
     */
    @Override
    public void reopenAfterInspection() {
        if (open) {
            System.out.println("[" + getIdentifier() + "] was not closed, so there is nothing to reopen.");
            return;
        }
        open = true;
        System.out.println("[" + getIdentifier() + "] reopened to visitors.");
    }

    /** The result of the most recent inspection. */
    @Override
    public String getLastInspection() {
        return lastInspection;
    }
}