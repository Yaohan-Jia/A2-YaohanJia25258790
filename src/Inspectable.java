/**
 * The contract for anything in the park that a member of staff can inspect for
 * safety: rides, toilets, and in the future car parks or first aid stations.
 *
 * The six methods here are only about being inspected. Nothing about waiting
 * lines, cycles or visitors is in this interface, because a toilet has to honour
 * the same contract as a roller coaster and a toilet has none of those things.
 * Anything a toilet could not honestly promise does not belong here.
 */
public interface Inspectable {

    /** The identifier the item is reported under while it is being inspected. */
    String getIdentifier();

    /** Whether the item can be used at the moment. */
    boolean isOpen();

    /** Takes the item out of service for as long as the inspection takes. */
    void closeForInspection();

    /** Records what the inspection found. */
    void recordInspection(String outcome);

    /** Puts the item back into service once the inspection is over. */
    void reopenAfterInspection();

    /** The result of the most recent inspection, or a message saying there has not been one. */
    String getLastInspection();
}