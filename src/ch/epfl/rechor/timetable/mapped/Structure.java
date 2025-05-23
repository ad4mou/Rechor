package ch.epfl.rechor.timetable.mapped;

import static ch.epfl.rechor.Preconditions.checkArgument;

/**
 * Represents the structure of flattened data
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public class Structure {
    private final int sizeTot;
    private final int[] tabOffset;
    private int size;

    /**
     * Constructor of a Structure
     * @param fields the different fields of data
     * @throws IllegalArgumentException if the field indexes are not in increasing order and start
     *                                  at 0
     */
    public Structure(Field... fields) {
        this.tabOffset = new int[fields.length];

        for (int i = 0; i < fields.length; i++) {
            checkArgument(fields[i].index == i);
            tabOffset[i] = size;
            size += FieldType.size(fields[i].type());
        }
        sizeTot = size;
    }

    /**
     * serves to simplify the creation of a new Field
     * @param index the index of the field in the structure
     * @param type  the type of the field
     * @return the new Field with the given attributes
     */
    public static Field field(int index, FieldType type) {
        return new Field(index, type);
    }

    /**
     * Returns the total size of the structure in bytes
     * @return the total size of the structure in bytes
     */
    public int totalSize() {
        return sizeTot;
    }

    /**
     * serves to know the position of the field of a certain element when all elements are in a
     * bytes table
     * @param fieldIndex   the index of the field
     * @param elementIndex the index of the element
     * @return the index in the bytes table
     * @throws IndexOutOfBoundsException if the index of the field is not valid
     */
    public int offset(int fieldIndex, int elementIndex) {
        return sizeTot * elementIndex + tabOffset[fieldIndex];
    }

    /**
     * Represents the different types of fields : 8, 16 or 32 bits
     */
    public enum FieldType {
        U8,
        U16,
        S32;

        static int size(FieldType type) {
            return switch (type) {
                case U8 -> 1;
                case U16 -> 2;
                case S32 -> 4;
            };
        }
    }

    /**
     * Represents a field of data in the structure
     * @param index the index of the field in the structure
     * @param type  the type of the field (number of bits)
     */
    public record Field(int index, FieldType type) {
        /**
         * Constructor that checks that types is not null
         * @throws NullPointerException if type is null
         */
        public Field {
            if (type == null) throw new NullPointerException();
        }
    }
}
