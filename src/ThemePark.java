import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The whole park. It holds every attraction, owns the park-wide counter that
 * those attractions report to, and answers the questions management asks: how
 * busy has each attraction been, and how many different people came today.
 *
 * The attractions are kept in a map keyed by identifier, which is what makes the
 * lookup in Part 6 a single get instead of a loop over all the attractions.
 */
public class ThemePark {

    private Map<String, Attraction> attractions;
    private ParkCounter counter;

    /** Creates an empty park with its own counter. */
    public ThemePark() {
        // HashMap because an identifier maps to exactly one attraction and the
        // park never needs the attractions in insertion order - when order
        // matters, getAllAttractions() sorts them by identifier.
        this.attractions = new HashMap<String, Attraction>();
        this.counter = new ParkCounter();
    }

    /**
     * Adds an attraction to the park.
     *
     * Registering is also the moment the attraction is connected to the park's
     * counter, so everything that runs afterwards adds to the same total.
     * Registering the same identifier twice is ignored instead of replacing the
     * attraction that is already there, because the first one may already have
     * visitors in its line.
     *
     * @param attraction the attraction to add
     * @throws IllegalArgumentException if no attraction is supplied
     */
    public void register(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("Cannot register nothing.");
        }
        if (attractions.containsKey(attraction.getIdentifier())) {
            System.out.println("[PARK] " + attraction.getIdentifier()
                    + " is already registered; the duplicate was ignored.");
            return;
        }
        attraction.setParkCounter(counter);
        attractions.put(attraction.getIdentifier(), attraction);
        System.out.println("[PARK] registered " + attraction.getKind() + " "
                + attraction.getIdentifier() + " (" + attraction.getName() + ").");
    }

    /**
     * Finds an attraction by its identifier, in a single lookup.
     *
     * @param identifier the identifier to look for
     * @return the attraction, or null when no attraction uses that identifier
     */
    public Attraction findByIdentifier(String identifier) {
        if (identifier == null) {
            System.out.println("[PARK] no identifier was supplied.");
            return null;
        }
        Attraction found = attractions.get(identifier.trim());
        if (found == null) {
            System.out.println("[PARK] no attraction uses identifier " + identifier + ".");
        } else {
            System.out.println("[PARK] " + identifier + " is " + found.getKind() + " " + found.getName() + ".");
        }
        return found;
    }

    /** How many attractions the park holds. */
    public int getAttractionCount() {
        return attractions.size();
    }

    /**
     * Returns every attraction, ordered by identifier.
     *
     * A HashMap does not keep any order, so the keys are copied into a list and
     * sorted first. Without this step reports and saved files would come out in
     * a different order on each run, which makes them impossible to compare.
     *
     * @return all attractions, sorted by identifier
     */
    public List<Attraction> getAllAttractions() {
        List<String> identifiers = new ArrayList<String>(attractions.keySet());
        Collections.sort(identifiers);
        List<Attraction> ordered = new ArrayList<Attraction>();
        for (String identifier : identifiers) {
            ordered.add(attractions.get(identifier));
        }
        return ordered;
    }

    /**
     * Returns the different people the park has served today.
     *
     * A visitor who went on three attractions appears in three histories but is
     * one entry here, because a HashSet uses Visitor's equals and hashCode to
     * decide whether two references are the same person.
     *
     * @return the distinct visitors served anywhere in the park
     */
    public Set<Visitor> getDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<Visitor>();
        for (Attraction attraction : attractions.values()) {
            for (Visitor served : attraction.getVisitHistory()) {
                distinct.add(served);
            }
        }
        return distinct;
    }

    /** How many different people the park has served today. */
    public int getDistinctVisitorCount() {
        return getDistinctVisitors().size();
    }

    /** Returns the counter every attraction in this park reports to. */
    public ParkCounter getCounter() {
        return counter;
    }

    /**
     * Returns the staff members currently operating an attraction, keyed by ID.
     *
     * The park is saved with one STAFF line per person and OPERATOR lines that
     * point at an ID, so the same person operating two attractions must only be
     * written once. That is why this returns a map and not a list.
     *
     * @return operators keyed by staff ID
     */
    public Map<String, Staff> getOperators() {
        // LinkedHashMap only so the saved file lists operators in a stable order.
        Map<String, Staff> operators = new LinkedHashMap<String, Staff>();
        for (Attraction attraction : getAllAttractions()) {
            Staff operator = attraction.getOperator();
            if (operator != null && !operators.containsKey(operator.getId())) {
                operators.put(operator.getId(), operator);
            }
        }
        return operators;
    }

    /**
     * Returns every visitor the park still holds a reference to - either waiting
     * in a line or already served - keyed by ID.
     *
     * These are the visitors a saved file has to contain, because the QUEUE and
     * HISTORY lines can only store IDs. Like the operators, each visitor appears
     * once even if several attractions know them.
     *
     * @return known visitors keyed by visitor ID
     */
    public Map<String, Visitor> getKnownVisitors() {
        Map<String, Visitor> known = new LinkedHashMap<String, Visitor>();
        for (Attraction attraction : getAllAttractions()) {
            for (Visitor waiting : attraction.getWaitingVisitors()) {
                if (!known.containsKey(waiting.getId())) {
                    known.put(waiting.getId(), waiting);
                }
            }
            for (Visitor served : attraction.getVisitHistory()) {
                if (!known.containsKey(served.getId())) {
                    known.put(served.getId(), served);
                }
            }
        }
        return known;
    }

    /** Prints the management report: one line per attraction, then the park totals. */
    public void printSummary() {
        System.out.println("[PARK] summary of " + attractions.size() + " attraction(s):");
        int totalSeats = 0;
        for (Attraction attraction : getAllAttractions()) {
            // "seats" and "distinct" are printed side by side on purpose, so the
            // difference between the two counts is visible in one line.
            System.out.println("    " + attraction.getKind() + " " + attraction.getIdentifier()
                    + " - seats served: " + attraction.getSeatsServed()
                    + " (" + attraction.getDistinctVisitCount() + " distinct), cycles run: "
                    + attraction.getCyclesRun() + ", waiting: " + attraction.getWaitingCount());
            totalSeats += attraction.getSeatsServed();
        }
        System.out.println("[PARK] seats served across all attractions: " + totalSeats
                + " (a visitor attending twice counts twice).");
        System.out.println("[PARK] distinct visitors admitted today: " + getDistinctVisitorCount()
                + " (a visitor attending twice counts once).");
    }
}