import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;

/**
 * The part every attraction has in common: an identifier, a name, the member of
 * staff operating it, the waiting line, the record of visitors already served,
 * how many cycles have run and the park-wide counter it reports to.
 *
 * It is abstract because "an attraction" on its own is not something the park
 * has. A ride and a show are. What they share is written here once, and the one
 * thing that differs - whether a cycle may run at all - is left to them.
 */
public abstract class Attraction implements Runnable {

    private String identifier;
    private String name;
    private int seatsPerCycle;
    private Staff operator;
    private Queue<Visitor> waitingLine;
    private List<Visitor> visitHistory;
    private int cyclesRun;
    private ParkCounter parkCounter;

    /**
     * Creates an attraction and checks the supplied details.
     *
     * @param identifier letters-and-digits ID, unique across the park
     * @param name       the attraction's name
     * @param seatsPerCycle how many visitors one cycle serves
     * @throws IllegalArgumentException if the identifier is blank or not
     *                                  letters and digits, the name is blank,
     *                                  or no seats are configured
     */
    protected Attraction(String identifier, String name, int seatsPerCycle) {
        // Checked here rather than in the subclasses, so Ride and Show both get
        // the same validation by calling super(...) and cannot forget it.
        if (identifier == null || identifier.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction identifier must not be blank.");
        }
        // Letters and digits only, because the identifier is also written into a
        // comma separated file and a comma in it would break the line.
        if (!identifier.trim().matches("[A-Za-z0-9]+")) {
            throw new IllegalArgumentException(
                    "Attraction identifier must be letters and digits only: " + identifier);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction name must not be blank.");
        }
        if (seatsPerCycle < 1) {
            throw new IllegalArgumentException("An attraction must serve at least one visitor per cycle.");
        }

        this.identifier = identifier.trim();
        this.name = name.trim();
        this.seatsPerCycle = seatsPerCycle;
        // ArrayDeque is the class the unit recommends for a queue: it adds at the
        // back and takes from the front, which is exactly first in, first served.
        this.waitingLine = new ArrayDeque<Visitor>();
        // A list and not a set, because the same visitor may be served here more
        // than once and every one of those visits has to be kept.
        this.visitHistory = new ArrayList<Visitor>();
        this.cyclesRun = 0;
    }

    /** Returns the attraction's unique identifier. */
    public String getIdentifier() {
        return identifier;
    }

    /** Returns the attraction's name. */
    public String getName() {
        return name;
    }

    /** Returns how many visitors one cycle serves. */
    public int getSeatsPerCycle() {
        return seatsPerCycle;
    }

    /** Returns the kind of attraction, as it is written to storage. */
    public abstract String getKind();

    /** Runs a single cycle, following this kind of attraction's own rule. */
    public abstract void runCycle();

    /**
     * Records the park-wide counter this attraction reports to.
     *
     * It is called when the attraction is registered with the park, so an
     * attraction that is never registered simply has no total to report to and
     * completeCycle() has to allow for that.
     *
     * @param parkCounter the park's shared counter
     */
    public void setParkCounter(ParkCounter parkCounter) {
        this.parkCounter = parkCounter;
    }

    /** Returns the member currently operating this attraction, or null. */
    public Staff getOperator() {
        return operator;
    }

    /** Whether anybody is currently operating this attraction. */
    public boolean hasOperator() {
        return operator != null;
    }

    /**
     * Assigns a member of staff to operate this attraction.
     *
     * An attraction that already has an operator is not refused: the new person
     * simply replaces the old one, which is what happens at a real shift change.
     *
     * @param staff the staff member who will operate the attraction
     * @throws IllegalArgumentException if no staff member is supplied
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("An attraction needs a real staff member to operate it.");
        }
        // Two different messages, so the log shows whether this was a first
        // assignment or somebody taking over.
        if (operator != null) {
            System.out.println("[" + identifier + "] " + operator.getName()
                    + " is replaced by " + staff.getName() + " as operator.");
        } else {
            System.out.println("[" + identifier + "] " + staff.getName() + " takes over as operator.");
        }
        this.operator = staff;
    }

    /** Removes whoever is operating this attraction, if anybody is. */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("[" + identifier + "] has no operator to remove.");
            return;
        }
        System.out.println("[" + identifier + "] " + operator.getName() + " stops operating this attraction.");
        this.operator = null;
    }

    /** Returns how many visitors are waiting. */
    public int getWaitingCount() {
        return waitingLine.size();
    }

    /**
     * Adds a visitor to the back of the waiting line.
     *
     * @param visitor the visitor joining the line
     * @throws IllegalArgumentException if no visitor is supplied
     */
    public void addVisitor(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Cannot add nobody to a waiting line.");
        }
        // offer() puts it at the back, so the queue itself keeps arrival order.
        waitingLine.offer(visitor);
        System.out.println("[" + identifier + "] " + visitor.getName() + " (ID " + visitor.getId()
                + ") joins the line; " + waitingLine.size() + " waiting.");
    }

    /**
     * Takes the visitor at the front of the line out of it.
     *
     * An empty line is not an error - it just means there is nobody to serve -
     * so this returns null and says so instead of throwing.
     *
     * @return the visitor who has waited longest, or null if the line is empty
     */
    public Visitor removeNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("[" + identifier + "] nobody is waiting, so nobody can be served.");
            return null;
        }
        System.out.println("[" + identifier + "] " + next.getName() + " (ID " + next.getId()
                + ") is next to be served; " + waitingLine.size() + " left in the line.");
        return next;
    }

    /** Prints the waiting line in the order the visitors joined it. */
    public void displayWaitingLine() {
        System.out.println("[" + identifier + "] waiting line (" + waitingLine.size() + " waiting):");
        if (waitingLine.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        // Iterating a queue goes from the front to the back, which is the order
        // the visitors will be served in.
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("    " + position + ". " + visitor);
            position++;
        }
    }

    /**
     * Adds a visitor to the record of visitors this attraction has served.
     *
     * Repeats are kept on purpose: the same person may be served several times,
     * and each of those is a seat that was used.
     *
     * @param visitor the visitor who has just been served
     * @throws IllegalArgumentException if no visitor is supplied
     */
    public void recordVisit(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Cannot record a visit for nobody.");
        }
        visitHistory.add(visitor);
        System.out.println("[" + identifier + "] " + visitor.getName()
                + " has now been served here " + getVisitCount(visitor) + " time(s); "
                + visitHistory.size() + " seat(s) recorded.");
    }

    /** Whether this visitor appears in the history at least once. */
    public boolean hasVisited(Visitor visitor) {
        // contains() uses Visitor.equals, which compares IDs, so it does not
        // matter whether the caller passes the same object or an equal one.
        return visitHistory.contains(visitor);
    }

    /** How many times this visitor appears in the history. */
    public int getVisitCount(Visitor visitor) {
        int count = 0;
        for (Visitor served : visitHistory) {
            if (served.equals(visitor)) {
                count++;
            }
        }
        return count;
    }

    /** How many seats have been served, counting a repeated visitor each time. */
    public int getSeatsServed() {
        return visitHistory.size();
    }

    /** How many different people appear in the history. */
    public int getDistinctVisitCount() {
        // A set drops the repeats, and it decides "same person" with Visitor's
        // equals and hashCode, so nothing here has to compare visitors by hand.
        return new HashSet<Visitor>(visitHistory).size();
    }

    /** Returns a copy of the history, in the order visitors were served. */
    public List<Visitor> getVisitHistory() {
        // A copy, so code outside cannot add to or clear the real history.
        return new ArrayList<Visitor>(visitHistory);
    }

    /** Returns a copy of the waiting line, front first. */
    public List<Visitor> getWaitingVisitors() {
        return new ArrayList<Visitor>(waitingLine);
    }

    /** Prints the history in the order the visitors were served. */
    public void displayHistory() {
        System.out.println("[" + identifier + "] visit history, in service order ("
                + visitHistory.size() + " seat(s), " + getDistinctVisitCount() + " distinct visitor(s)):");
        if (visitHistory.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        for (Visitor served : visitHistory) {
            System.out.println("    " + served);
        }
    }

    /**
     * Prints the history ordered by age, youngest first.
     * This uses Visitor's natural order, so no comparator is needed.
     */
    public void displayHistoryByAge() {
        // The history is copied before sorting so the real order of service is
        // never disturbed by showing it in a different order.
        List<Visitor> ordered = new ArrayList<Visitor>(visitHistory);
        Collections.sort(ordered);
        System.out.println("[" + identifier + "] visit history, ordered by age (youngest first):");
        printHistory(ordered);
    }

    /** Prints the history ordered by name and then ticket type, using the comparator. */
    public void displayHistoryByNameThenTicket() {
        List<Visitor> ordered = new ArrayList<Visitor>(visitHistory);
        Collections.sort(ordered, new VisitorNameComparator());
        System.out.println("[" + identifier + "] visit history, ordered by name then ticket type:");
        printHistory(ordered);
    }

    /**
     * Prints an already ordered list of visitors, or says it is empty.
     * Shared by the two sorted displays, because only the sorting differs.
     *
     * @param ordered the visitors, already in the order to print
     */
    private void printHistory(List<Visitor> ordered) {
        if (ordered.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        for (Visitor visitor : ordered) {
            System.out.println("    " + visitor);
        }
    }

    /** Returns how many cycles this attraction has run today. */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Puts a cycle count back, used only when a saved park is restored.
     *
     * @param cycles the number of cycles that had already run
     * @throws IllegalArgumentException if the number is negative
     */
    public void restoreCyclesRun(int cycles) {
        if (cycles < 0) {
            throw new IllegalArgumentException("A cycle count cannot be negative: " + cycles);
        }
        this.cyclesRun = cycles;
    }

    /**
     * Finishes a cycle: counts it, adds the served visitors to the park-wide
     * total and reports the result.
     *
     * Both runCycle() implementations end with this call, so the counting and the
     * reporting happen in one place for every kind of attraction.
     *
     * @param served how many visitors this cycle served
     */
    protected void completeCycle(int served) {
        cyclesRun++;
        // The counter is only there once the attraction is registered with the
        // park, so it is checked before use.
        if (parkCounter != null) {
            parkCounter.addVisitorsServed(served);
        }
        System.out.println("[" + identifier + "] cycle complete: " + served + " visitor(s) served, "
                + cyclesRun + " cycle(s) so far.");
    }

    /**
     * Part 8 hook: an attraction is a task, so a pool of worker threads can run
     * several attractions at the same time.
     *
     * The short pause stands in for the time a cycle takes in real life. Without
     * it the first thread would finish before the second one started and the
     * console would show no overlap at all.
     */
    @Override
    public void run() {
        try {
            Thread.sleep(120);
        } catch (InterruptedException e) {
            // Somebody asked this thread to stop, so the cycle is left unrun.
            // The interrupt flag is set again so the caller can see it happened.
            Thread.currentThread().interrupt();
            System.out.println("[" + identifier + "] interrupted before its cycle.");
            return;
        }
        System.out.println("[" + identifier + "] starting a cycle on " + Thread.currentThread().getName());
        runCycle();
    }

    /** The attraction's details, in a form that reads well on the console. */
    @Override
    public String toString() {
        // An attraction may have no operator yet, and printing "null" for that
        // would look like a bug rather than a state.
        String operatorName = (operator == null) ? "none" : operator.getName();
        return getKind() + " " + identifier + " (" + name + "), seats per cycle: " + seatsPerCycle
                + ", operator: " + operatorName + ", waiting: " + waitingLine.size()
                + ", seats served: " + visitHistory.size() + ", cycles run: " + cyclesRun;
    }
}