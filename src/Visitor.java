/**
 * A park visitor. Visitors join the waiting line of an attraction and can be
 * served more than once during the day, so two Visitor objects are only the same
 * person when their IDs match.
 *
 * The class also has a natural order (youngest first), which is what Part 1 asks
 * for and what the first of the two history orders in Part 4 uses.
 */
public class Visitor implements Comparable<Visitor> {

    private String id;
    private String name;
    private int age;
    private String ticketType;

    /**
     * Creates a visitor and checks the details straight away.
     *
     * @param id         digits-only visitor ID
     * @param name       visitor's name
     * @param age        age in years
     * @param ticketType the ticket the visitor holds, for example "Day pass"
     * @throws IllegalArgumentException if an ID is not digits, a name or ticket
     *                                  is blank, or the age is outside 0-120
     */
    public Visitor(String id, String name, int age, String ticketType) {
        // All the checks are in the constructor so a Visitor object can never
        // exist in an invalid state, and the getters can stay dumb.
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Visitor ID must not be blank.");
        }
        if (!id.trim().matches("\\d+")) {
            throw new IllegalArgumentException("Visitor ID must be digits only: " + id);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Visitor name must not be blank.");
        }
        // 0 to 120 is a loose range, it only rules out typos like -5 or 300.
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Visitor age is out of range: " + age);
        }
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("Ticket type must not be blank.");
        }

        this.id = id.trim();
        this.name = name.trim();
        this.age = age;
        this.ticketType = ticketType.trim();
    }

    /**
     * Second way of building a visitor, for when no ticket has been sold yet.
     * The visitor is assumed to hold a standard day pass.
     *
     * @param id   digits-only visitor ID
     * @param name visitor's name
     * @param age  age in years
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, "Day pass");
    }

    /** Returns the visitor's ID. */
    public String getId() {
        return id;
    }

    /** Returns the visitor's name. */
    public String getName() {
        return name;
    }

    /** Returns the visitor's age. */
    public int getAge() {
        return age;
    }

    /** Returns the ticket the visitor holds. */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Orders visitors by age, youngest first. Visitors of the same age are
     * ordered by ID, so the same list always sorts into exactly the same order
     * and the output can be compared between runs.
     *
     * @param other the visitor being compared with
     * @return negative, zero or positive, as usual for compareTo
     */
    @Override
    public int compareTo(Visitor other) {
        if (this.age != other.age) {
            return this.age - other.age;
        }
        // Same age, so fall back to the ID to keep the order stable.
        return this.id.compareTo(other.id);
    }

    /**
     * Two visitors are the same person when their IDs match.
     * This is what lets a HashSet count a visitor once no matter how many
     * attractions they went on, and it also makes contains() work on a list.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Visitor)) {
            return false;
        }
        Visitor other = (Visitor) o;
        return this.id.equals(other.id);
    }

    /** Hash code follows equals: visitors with the same ID share a hash code. */
    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /** All the details, in a form that reads well on the console. */
    @Override
    public String toString() {
        return "Visitor ID: " + id + ", Name: " + name + ", Age: " + age + ", Ticket: " + ticketType;
    }
}