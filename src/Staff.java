/**
 * A member of park staff. Staff are the ones who operate attractions and carry
 * out the safety inspections, so other objects keep a reference to a Staff
 * object instead of just a name or an ID.
 *
 * Fields are private and there are only getters, because the brief asks that
 * outside code can read a staff member but never put one into an invalid state.
 * An object is either built correctly by a constructor or not built at all.
 */
public class Staff {

    private String id;
    private String name;
    private int age;
    private String role;

    /**
     * Creates a member of staff and checks the details straight away.
     *
     * @param id   digits-only staff ID
     * @param name staff member's name
     * @param age  age in years
     * @param role what this person does, for example "Ride operator"
     * @throws IllegalArgumentException if an ID is not digits, a name or role
     *                                  is blank, or the age is outside 16-75
     */
    public Staff(String id, String name, int age, String role) {
        // Every check happens here, so no other method has to worry about a
        // Staff object holding a blank name or a negative age.
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff ID must not be blank.");
        }
        if (!id.trim().matches("\\d+")) {
            throw new IllegalArgumentException("Staff ID must be digits only: " + id);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff name must not be blank.");
        }
        if (age < 16 || age > 75) {
            throw new IllegalArgumentException("Staff age is outside the working range 16-75: " + age);
        }
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff role must not be blank.");
        }

        // trim() so that a name typed with a space on the end does not break
        // comparisons or the saved file.
        this.id = id.trim();
        this.name = name.trim();
        this.age = age;
        this.role = role.trim();
    }

    /**
     * Second way of building a staff member, for when the caller does not
     * supply a role. A general attendant is assumed.
     *
     * This uses this(...) on purpose: the checks and the trimming stay in one
     * place instead of being copied into a second constructor.
     *
     * @param id   digits-only staff ID
     * @param name staff member's name
     * @param age  age in years
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, "Attendant");
    }

    /** Returns the staff member's ID. */
    public String getId() {
        return id;
    }

    /** Returns the staff member's name. */
    public String getName() {
        return name;
    }

    /** Returns the staff member's age. */
    public int getAge() {
        return age;
    }

    /** Returns what this person does at the park. */
    public String getRole() {
        return role;
    }

    /**
     * Inspects anything the park treats as inspectable.
     *
     * The parameter is the Inspectable interface, not Ride, so the same method
     * can inspect a ride or a toilet and nothing in here has to know which one
     * it got. The three steps are always the same: close the object, write down
     * the result and open it again.
     *
     * @param item    the ride, toilet or other facility being checked
     * @param outcome what the inspection found
     * @throws IllegalArgumentException if there is nothing to inspect or no
     *                                  outcome was supplied
     */
    public void performInspection(Inspectable item, String outcome) {
        if (item == null) {
            throw new IllegalArgumentException("There is nothing to inspect.");
        }
        if (outcome == null || outcome.trim().isEmpty()) {
            throw new IllegalArgumentException("An inspection must record an outcome.");
        }

        // Close first, so the object is out of service while it is being checked.
        item.closeForInspection();
        System.out.println("[INSPECTION] " + name + " (" + role + ") is inspecting "
                + item.getIdentifier() + "; open while inspected = " + item.isOpen());

        // The staff member's name is put in front of the result, so the history
        // of inspections says who did them.
        item.recordInspection(name + " - " + outcome.trim());
        item.reopenAfterInspection();
        System.out.println("[INSPECTION] " + item.getIdentifier() + " is back in service; open = "
                + item.isOpen() + ", last result: " + item.getLastInspection());
    }

    /**
     * Two staff members are the same person when their IDs match.
     * The ID is the only thing compared, so the same person can exist as two
     * objects and still not be counted twice in a set or a contains() check.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        // instanceof also takes care of null and of other classes.
        if (!(o instanceof Staff)) {
            return false;
        }
        Staff other = (Staff) o;
        return this.id.equals(other.id);
    }

    /**
     * Hash code follows equals: staff with the same ID must give the same hash,
     * otherwise a HashSet would keep two copies of the same person.
     */
    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /** All the details, in a form that reads well on the console. */
    @Override
    public String toString() {
        return "Staff ID: " + id + ", Name: " + name + ", Age: " + age + ", Role: " + role;
    }
}