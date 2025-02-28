package ch.epfl.rechor.journey;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import ch.epfl.rechor.Preconditions;

public class PackedCriteria {

    private PackedCriteria(){}

    /**
     * Packs the given values of arrival minutes, changes, and payload into a single long.
     * - The 7 most significant bits store the arrival minutes.
     * - The next 7 bits store the number of changes.
     * - The least significant 32 bits store the payload.
     *
     * @param arrMins The arrival minutes (between -240 and 2880).
     * @param changes The number of changes (0 to 127).
     * @param payload The payload to store (a 32-bit integer).
     * @return A long representing the packed criteria.
     */
    public static long pack(int arrMins, int changes, int payload){
        Preconditions.checkArgument((arrMins < 2880)&&( arrMins>= -240));
        Preconditions.checkArgument(changes >> 7 == 0);

        arrMins += 240;
        arrMins = arrMins << 7;
        int criteria = arrMins | changes;

        return (long) criteria << 32 | Integer.toUnsignedLong(payload);

    }

    /**
     * Verifies if the packed criteria contains departure minutes.
     *
     * @param criteria The packed criteria.
     * @return True if the packed criteria contains departure minutes; false otherwise.
     */
    public static boolean hasDepMins( long criteria){
        return (criteria & 0x7FF8000000000000L) != 0;
    }

    /**
     * Gives the departure minutes from the packed criteria.
     *
     * @param criteria The packed criteria.
     * @return The departure minutes.
     * @throws IllegalArgumentException If the packed criteria does not contain departure minutes.
     */
    public static int depMins(long criteria){
        Preconditions.checkArgument(hasDepMins(criteria));

        criteria = criteria >>> 51;
        criteria = criteria & 0xFFF;
        int depMins = (int) criteria;

        return 4095 - depMins - 240 ;
    }

    /**
     * Gives the arrival minutes from the packed criteria.
     *
     * @param criteria The packed criteria.
     * @return The arrival minutes.
     */
    public static int arrMins(long criteria){
        criteria = criteria >>> 39;
        criteria = criteria & 4095;
        int arrMins = (int) criteria;

        return arrMins - 240;
    }

    /**
     * Gives the number of changes from the packed criteria.
     *
     * @param criteria The packed criteria.
     * @return The number of changes.
     */
    public static int changes(long criteria){
        criteria = criteria >>> 32;
        criteria = criteria & 127;
        int changes = (int) criteria;

        return changes;
    }

    /**
     * Gives the payload from the packed criteria.
     *
     * @param criteria The packed criteria.
     * @return The payload.
     */
    public static int payload(long criteria){
        return (int) criteria;
    }

    /**
     * @param criteria1 packed criteria 1
     * @param criteria2  packed criteria 2
     * @return True if the first criteria dominates or is equal to the second; false otherwise.
     * @throws IllegalArgumentException If a criteria  has departure minutes whilst the other doesn't.
     */
    public static boolean dominatesOrIsEqual(long criteria1, long criteria2){
        Preconditions.checkArgument(hasDepMins(criteria1) == hasDepMins(criteria2));

        boolean arr = arrMins(criteria1) <= arrMins(criteria2);
        boolean changes = changes(criteria1) <= changes(criteria2);
        if (hasDepMins(criteria1)) {
            boolean dep = depMins(criteria1) >= depMins(criteria2);
            return dep && arr && changes;
        }
        return arr && changes;
    }

    /**
     * Removes the departure minutes from the packed criteria.
     *
     * @param criteria The packed criteria.
     * @return The packed criteria with the departure minutes removed.
     */
    public static long withoutDepMins(long criteria){
        return criteria & 0x8007FFFFFFFFFFFFL;
    }

    /**
     * Adds the specified departure minutes to the packed criteria.
     *
     * @param criteria The packed criteria.
     * @param depMins1 The departure minutes to add.
     * @return The packed criteria with the added departure minutes.
     */
    public static long withDepMins(long criteria, int depMins1){

        depMins1+=240;
        depMins1 = 4095 - depMins1;
        return withoutDepMins(criteria) | (Integer.toUnsignedLong(depMins1) <<51);
    }

    /**
     * Adds a change to the packed criteria.
     * @param criteria The packed criteria.
     * @return The packed criteria with an additional change.
     */
    public static long withAdditionalChange(long criteria){
        return criteria + (1L << 32);

    }

    /**
     * Sets the payload in the packed criteria.
     * @param criteria The packed criteria.
     * @param payload1 The new payload to set.
     * @return The packed criteria with the updated payload.
     */
    public static long withPayload(long criteria, int payload1){
        return (criteria & 0xFFFFFFFF00000000L) | Integer.toUnsignedLong(payload1);
    }









}
