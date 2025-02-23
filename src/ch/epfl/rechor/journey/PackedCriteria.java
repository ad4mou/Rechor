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
        return criteria >> 51 != 0;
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

        criteria = criteria >> 51;
        int depMins = (int) criteria;

        return depMins ; // j ai enleve le -240 car a aucun moment on le met en place enfaite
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
     * Compares two packed criteria to determine if the first criteria either dominates or is equal to the second.
     * A criteria dominates another if:
     * - It has the same presence of departure minutes (either both have them or neither do).
     * - Its arrival minutes are less than or equal to the second criteria.
     * - Its number of changes is less than or equal to the second criteria.
     * - If both criteria contain departure minutes, the departure minutes of the first must be greater than or equal to the second.
     *
     * @param criteria1 The first packed criteria.
     * @param criteria2 The second packed criteria.
     * @return True if the first criteria dominates or is equal to the second; false otherwise.
     * @throws IllegalArgumentException If the two criteria do not have the same departure minutes status.
     */
    public static boolean dominatesOrIsEqual(long criteria1, long criteria2){
        boolean one = hasDepMins(criteria1);
        boolean two = hasDepMins(criteria2);
        boolean equal = (one == two);
        Preconditions.checkArgument(equal);
        boolean arr = arrMins(criteria1) <= arrMins(criteria2);
        boolean changes = changes(criteria1) <= changes(criteria2);
        if (one) {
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
        long minus1 = (long) -1 >>> 13;
        return criteria & minus1;
    }

    /**
     * Adds the specified departure minutes to the packed criteria.
     *
     * @param criteria The packed criteria.
     * @param depMins1 The departure minutes to add.
     * @return The packed criteria with the added departure minutes.
     */
    public static long withDepMins(long criteria, int depMins1){
        return criteria | ((long) depMins1<<51);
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
     *
     * @param criteria The packed criteria.
     * @param payload1 The new payload to set.
     * @return The packed criteria with the updated payload.
     */
    public static long withPayload(long criteria, int payload1){
        long criteria2 = criteria >> 32;
        criteria2 = criteria << 32;
        return criteria2 | payload1;
    }









}
