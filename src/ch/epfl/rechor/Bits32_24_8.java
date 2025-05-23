package ch.epfl.rechor;


import static ch.epfl.rechor.Preconditions.checkArgument;

/**
 * contains tools to manipulate the 24 and 8 bits numbers packed in 32 bits integer numbers
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public final class Bits32_24_8 {
    private Bits32_24_8() {
    }

    /**
     * Packs a 24-bit value and an 8-bit value into a single 32-bit integer
     *
     * @param bits24 The 24-bit value to be packed
     * @param bits8  The 8-bit value to be packed
     * @return The packed 32-bit integer containing both values
     * @throws IllegalArgumentException If the 8-bit value is greater than 255 or the 24-bit value
     *                                  is greater than 16777215
     */
    public static int pack(int bits24, int bits8) {
        checkArgument(bits8 >> 8 == 0);
        checkArgument(bits24 >> 24 == 0);

        return bits24 << 8 | bits8;
    }

    /**
     * Unpacks the 24-bit value from a 32-bit packed integer
     *
     * @param bits32 The packed 32-bit integer
     * @return The 24-bit value extracted from the packed integer
     */
    public static int unpack24(int bits32) {
        return bits32 >>> 8;
    }

    /**
     * Unpacks the 8-bit value from a 32-bit packed integer
     *
     * @param bits32 The packed 32-bit integer
     * @return The 8-bit value extracted from the packed integer
     */
    public static int unpack8(int bits32) {
        return bits32 & 255;
    }
}
