package ch.epfl.rechor;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

/**
 * contains tools to manipulated int ranges packed in a 32 bit int number
 */
public final class PackedRange {
    private PackedRange() {
    }

    /**
     * Packs a start value (inclusive) and an end value (exclusive) into a single 32-bit integer.
     *
     * @param startInclusive The inclusive start value of the range.
     * @param endExclusive   The exclusive end value of the range.
     * @return A packed 32-bit integer representing the range.
     * @throws IllegalArgumentException If the start value or the length exceeds the allowed range.
     */
    public static int pack(int startInclusive, int endExclusive) {
        int length = endExclusive - startInclusive;
        Preconditions.checkArgument(startInclusive >>> 24 == 0);
        Preconditions.checkArgument(length >>> 8 == 0);

        return Bits32_24_8.pack(startInclusive, length);
    }

    /**
     * Extracts the length of the range from the packed 32-bit integer.
     *
     * @param interval The packed 32-bit integer representing the range.
     * @return The length of the range.
     */
    public static int length(int interval) {
        return Bits32_24_8.unpack8(interval);
    }

    /**
     * Extracts the start value (inclusive) of the range from the packed 32-bit integer.
     *
     * @param interval The packed 32-bit integer representing the range.
     * @return The start value (inclusive) of the range.
     */
    public static int startInclusive(int interval) {
        return Bits32_24_8.unpack24(interval);
    }

    /**
     * Extracts the end value (exclusive) of the range from the packed 32-bit integer.
     *
     * @param interval The packed 32-bit integer representing the range.
     * @return The end value (exclusive) of the range.
     */
    public static int endExclusive(int interval) {
        return Bits32_24_8.unpack24(interval) + Bits32_24_8.unpack8(interval);

    }
}
