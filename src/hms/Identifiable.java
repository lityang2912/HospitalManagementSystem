package hms;

/**
 * Anything stored in a text file with an ID of the form PREFIX + number
 * (A001, B001, F001, P001, ...).
 *
 * Model classes implement this so that one shared IdGenerator can work out
 * the next free ID for any of them without knowing which class it is
 * looking at - the generator only ever calls getId().
 *
 * @author Yousef
 */
public interface Identifiable {

    /** The record's unique ID, e.g. "A007". */
    String getId();
}
