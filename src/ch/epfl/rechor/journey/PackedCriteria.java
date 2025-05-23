package ch.epfl.rechor.journey;

import static ch.epfl.rechor.Preconditions.checkArgument;


/**
 * contains tools to manipulate packed optimization criteria
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public class PackedCriteria {
    private static final int MIN_TIME = 240;
    private static final int MAX_TIME = 2880;
    private static final int MASK_12BITS = 4095;
    private static final int MASK_7BITS = 127;
    private static final long MASK_DEPMINS = 0x8007FFFFFFFFFFFFL;
    private static final long MASK_CRITERIA = 0xFFFFFFFF00000000L;
    private static final int ARR_START = 39;
    private static final int DEP_START = 51;
    private static final int INTEGER_BIT_SIZE = 32;


    private PackedCriteria() {
    }

    /**
     * Packs the given values of arrival minutes, changes, and payload into a single long
     *
     * @param arrMins The arrival minutes (between -MIN_CONSTANT and 2880)
     * @param changes The number of changes (0 to 127)
     * @param payload The payload to store (a 32-bit integer)
     * @return A long representing the packed criteria
     */
    public static long pack(int arrMins, int changes, int payload) {
        checkArgument((arrMins < MAX_TIME) && (arrMins >= -MIN_TIME));
        checkArgument(changes >> 7 == 0);

        arrMins += MIN_TIME;
        arrMins = arrMins << 7;
        int criteria = arrMins | changes;

        return Integer.toUnsignedLong(criteria) << INTEGER_BIT_SIZE |
                                                                Integer.toUnsignedLong(payload);
    }

    /**
     * Verifies if the packed criteria contains departure minutes
     *
     * @param criteria The packed criteria
     * @return True if the packed criteria contains departure minutes, false otherwise
     */
    public static boolean hasDepMins(long criteria) {
        return (criteria & 0x7FF8000000000000L) != 0;
    }

    /**
     * Gives the departure minutes from the packed criteria
     *
     * @param criteria The packed criteria
     * @return The departure minutes
     * @throws IllegalArgumentException If the packed criteria does not contain departure minutes
     */
    public static int depMins(long criteria) {
        checkArgument(hasDepMins(criteria));
        
        criteria = criteria >>> DEP_START;
        criteria = criteria & MASK_12BITS;

        return MASK_12BITS - (int) criteria - MIN_TIME;
    }

    /**
     * returns The arrival minutes of the packed criteria
     *
     * @param criteria The packed criteria
     * @return The arrival minutes of the packed criteria
     */
    public static int arrMins(long criteria) {
        criteria = criteria >>> ARR_START;
        criteria = criteria & MASK_12BITS;
        return (int) criteria - MIN_TIME;
    }

    /**
     * Gives the number of changes from the packed criteria
     *
     * @param criteria The packed criteria
     * @return The number of changes
     */
    public static int changes(long criteria) {
        criteria = criteria >>> INTEGER_BIT_SIZE;
        criteria = criteria & MASK_7BITS;

        return (int) criteria;
    }

    /**
     * Gives the payload from the packed criteria
     *
     * @param criteria The packed criteria
     * @return The payload
     */
    public static int payload(long criteria) {
        return (int) criteria;
    }

    /**
     * returns True if the first criteria dominates or is equal to the second, false otherwise
     *
     * @param criteria1 packed criteria 1
     * @param criteria2 packed criteria 2
     * @return True if the first criteria dominates or is equal to the second, false otherwise
     * @throws IllegalArgumentException If a criteria  has departure minutes whilst the other
     *                                  doesn't
     */
    public static boolean dominatesOrIsEqual(long criteria1, long criteria2) {
        checkArgument(hasDepMins(criteria1) == hasDepMins(criteria2));

        boolean arr = arrMins(criteria1) <= arrMins(criteria2);
        boolean changes = changes(criteria1) <= changes(criteria2);
        boolean dep = !hasDepMins(criteria1) || depMins(criteria1) >= depMins(criteria2);

        return dep && arr && changes;
    }

    /**
     * Removes the departure minutes from the packed criteria
     *
     * @param criteria The packed criteria
     * @return The packed criteria with the departure minutes removed
     */
    public static long withoutDepMins(long criteria) {
        return criteria & MASK_DEPMINS;
    }

    /**
     * Adds the specified departure minutes to the packed criteria
     *
     * @param criteria The packed criteria
     * @param depMins1 The departure minutes to add
     * @return The packed criteria with the added departure minutes
     */
    public static long withDepMins(long criteria, int depMins1) {

        depMins1 = MASK_12BITS - depMins1 - MIN_TIME;
        return withoutDepMins(criteria) | (Integer.toUnsignedLong(depMins1) << DEP_START);
    }

    /**
     * Adds a change to the packed criteria
     *
     * @param criteria The packed criteria
     * @return The packed criteria with an additional change
     */
    public static long withAdditionalChange(long criteria) {;
        return criteria + (1L << INTEGER_BIT_SIZE);

    }

    /**
     * Sets the payload in the packed criteria
     *
     * @param criteria The packed criteria
     * @param payload1 The new payload to set
     * @return The packed criteria with the updated payload
     */
    public static long withPayload(long criteria, int payload1) {
        return (criteria & MASK_CRITERIA) | Integer.toUnsignedLong(payload1);
    }
}
