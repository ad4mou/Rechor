package ch.epfl.rechor.timetable.mapped;


import java.nio.ByteBuffer;

import static ch.epfl.rechor.Preconditions.checkArgument;


/**
 * represents a structured bytes table
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public class StructuredBuffer {
    private final ByteBuffer buffer;
    private final Structure structure;

    /**
     * creates a structure bytes table
     * @param structure the structure that the table follows
     * @param buffer    the bytes table
     * @throws IllegalArgumentException if the sizes of the buffer and the structure are not
     *                                  compatible
     */
    public StructuredBuffer(Structure structure, ByteBuffer buffer) {
        checkArgument(buffer.capacity() % structure.totalSize() == 0);
        this.buffer = buffer;
        this.structure = structure;
    }

    /**
     * Returns the number of elements that the table contains
     * @return the number of elements that the table contains
     */
    public int size() {
        return buffer.capacity() / structure.totalSize();
    }


    /**
     * Returns the unsigned 8 bits int corresponding to the given element's field in the table
     * @param fieldIndex   the index of the field
     * @param elementIndex the index of the element
     * @return the unsigned 8 bits int corresponding to the given element's field in the table
     * @throws IndexOutOfBoundsException if one of the indexes is invalid
     */
    public int getU8(int fieldIndex, int elementIndex) {
        return Byte.toUnsignedInt(buffer.get(structure.offset(fieldIndex, elementIndex)));
    }

    /**
     * Returns the unsigned 16 bits int corresponding to the given element's field in the table
     * @param fieldIndex   the index of the field
     * @param elementIndex the index of the element
     * @return the unsigned 16 bits int corresponding to the given element's field in the table
     * @throws IndexOutOfBoundsException if one of the indexes is invalid
     */
    public int getU16(int fieldIndex, int elementIndex) {
        return Short.toUnsignedInt(buffer.getShort(structure.offset(fieldIndex, elementIndex)));
    }

    /**
     * Returns the 32 bits int corresponding to the given element's field in the table
     * @param fieldIndex   the index of the field
     * @param elementIndex the index of the element
     * @return the 32 bits int corresponding to the given element's field in the table
     * @throws IndexOutOfBoundsException if one of the indexes is invalid
     */
    public int getS32(int fieldIndex, int elementIndex) {
        return buffer.getInt(structure.offset(fieldIndex, elementIndex));
    }


}
