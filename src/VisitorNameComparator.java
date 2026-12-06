import java.util.Comparator;

/**
 * The second order the visit history can be shown in: by name, and when two
 * visitors have the same name, by ticket type.
 *
 * It is a normal class and not a lambda because that is how the comparator was
 * written in the Module 4 activity, and because the ordering gets a name that
 * can be used again somewhere else in the program.
 */
public class VisitorNameComparator implements Comparator<Visitor> {

    /**
     * Compares two visitors by name first. Names are compared ignoring upper and
     * lower case so "amy chen" and "Amy Chen" end up next to each other.
     *
     * @param a the first visitor
     * @param b the second visitor
     * @return a negative number, zero or a positive number, as usual for compare
     */
    @Override
    public int compare(Visitor a, Visitor b) {
        int byName = a.getName().compareToIgnoreCase(b.getName());
        if (byName != 0) {
            return byName;
        }
        // Same name, so the ticket type decides, otherwise the order of two
        // visitors with the same name would change between runs.
        return a.getTicketType().compareToIgnoreCase(b.getTicketType());
    }
}