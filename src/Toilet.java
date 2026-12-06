/**
 * A toilet in the park. It is a facility, not an attraction, so it has no
 * waiting line, no visit history and no cycles. The only thing it has in common
 * with a ride is that staff can inspect it. That is the reason Inspectable is an
 * interface: a toilet and a ride do not share a parent class, but they can both
 * promise the same six methods, so one method in Staff can inspect either.
 */
public class Toilet implements Inspectable {

    // Same identifier idea as an attraction, so it can be named in an inspection.
    private String identifier;
    private String description;
    private boolean open;
    private String lastInspection;

    /**
     * Creates a toilet. It starts open because nobody has inspected it yet.
     *
     * @param identifier  letters-and-digits ID, unique across the park
     * @param description where it is, for example "North Plaza toilet"
     * @throws IllegalArgumentException if the identifier or description is blank
     */
    public Toilet(String identifier, String description) {
        // Same checks as an attraction: blank is not an ID and anything other
        // than letters and digits would make the saved file hard to split later.
        if (identifier == null || identifier.trim().isEmpty()) {
            throw new IllegalArgumentException("Toilet identifier must not be blank.");
        }
        if (!identifier.trim().matches("[A-Za-z0-9]+")) {
            throw new IllegalArgumentException(
                    "Toilet identifier must be letters and digits only: " + identifier);
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Toilet description must not be blank.");
        }
        this.identifier = identifier.trim();
        this.description = description.trim();
        this.open = true;
        this.lastInspection = "Not inspected yet";
    }

    /** Returns the identifier the toilet is reported under. */
    @Override
    public String getIdentifier() {
        return identifier;
    }

    /** Returns where the toilet is. */
    public String getDescription() {
        return description;
    }

    /** Whether the toilet may be used at the moment. */
    @Override
    public boolean isOpen() {
        return open;
    }

    /**
     * Closes the toilet while it is being inspected.
     * If it is already closed there is nothing to do, so it only says so.
     */
    @Override
    public void closeForInspection() {
        if (!open) {
            System.out.println("[" + identifier + "] is already closed for inspection.");
            return;
        }
        open = false;
        System.out.println("[" + identifier + "] closed to visitors for inspection.");
    }

    /**
     * Records what the inspection found.
     * An empty result would mean the toilet was inspected without anything being
     * written down, which is the same as not recording it at all.
     *
     * @throws IllegalArgumentException if the outcome is empty
     */
    @Override
    public void recordInspection(String outcome) {
        if (outcome == null || outcome.trim().isEmpty()) {
            throw new IllegalArgumentException("An inspection must record an outcome.");
        }
        this.lastInspection = outcome.trim();
        System.out.println("[" + identifier + "] inspection recorded: " + lastInspection);
    }

    /**
     * Puts the toilet back into use once the inspection is over.
     * Reopening something that was never closed is not an error, so it only
     * prints a message instead of changing the state.
     */
    @Override
    public void reopenAfterInspection() {
        if (open) {
            System.out.println("[" + identifier + "] was not closed, so there is nothing to reopen.");
            return;
        }
        open = true;
        System.out.println("[" + identifier + "] reopened to visitors.");
    }

    /** The result of the most recent inspection. */
    @Override
    public String getLastInspection() {
        return lastInspection;
    }

    /** The toilet's details, in a form that reads well on the console. */
    @Override
    public String toString() {
        return "Toilet " + identifier + " (" + description + "), open: " + open
                + ", last inspection: " + lastInspection;
    }
}