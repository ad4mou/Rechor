package ch.epfl.rechor;

/**
 * Preconditions has a single method that helps simplify readablity when chechking for an excpetion.
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

public final class Preconditions {

    /**
     * private constructor to make it impossible to instantiate this class
     */
    private Preconditions() {
    }

    /**
     * verifies a given condition
     * @param shouldBeTrue the condition to verify
     * @throws IllegalArgumentException if the condition is false
     */
    public static void checkArgument(boolean shouldBeTrue) {
        if (!shouldBeTrue) {
            throw new IllegalArgumentException();
        }
    }
}