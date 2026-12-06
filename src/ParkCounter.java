/**
 * The park-wide count of visitors served today, shared by every attraction that
 * is running at the same time.
 *
 * Both methods are synchronized because total += n is not really one step: the
 * value is read, the addition is done, then the result is written back. If two
 * threads get to that at the same time they can both read the old total and one
 * of the additions is lost. Keeping the whole update inside the lock means the
 * number comes out right whatever order the threads run in.
 */
public class ParkCounter {

    private int totalVisitorsServed;

    /**
     * Adds to the park-wide total.
     *
     * @param served how many visitors were just served
     * @throws IllegalArgumentException if the number is negative
     */
    public synchronized void addVisitorsServed(int served) {
        // A negative number would mean visitors were un-served, which can only
        // be a mistake in the caller, so it stops here.
        if (served < 0) {
            throw new IllegalArgumentException("Cannot add a negative number of visitors: " + served);
        }
        totalVisitorsServed += served;
    }

    /**
     * Returns the park-wide total served so far.
     * Also synchronized, so a thread reading the total cannot see a half
     * finished update from another thread.
     *
     * @return visitors served by all attractions together
     */
    public synchronized int getTotalVisitorsServed() {
        return totalVisitorsServed;
    }

    /** Puts the total back to zero, for the start of a new day. */
    public synchronized void reset() {
        totalVisitorsServed = 0;
    }
}