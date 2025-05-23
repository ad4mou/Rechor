package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Platforms;
import java.nio.ByteBuffer;
import java.util.List;
import static ch.epfl.rechor.timetable.mapped.Structure.field;


/**
 * represents a flattened platforms table
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public final class BufferedPlatforms implements Platforms {
    private static final int NAME_ID = 0;
    private static final int STATION_ID = 1;
    private final List<String> stringTable;
    private final StructuredBuffer buffer;

    /**
     * creates a table of platforms
     * @param stringTable the List of Strings used to find the values referenced in the data
     * @param buffer      the byte table containing all the data
     */
    public BufferedPlatforms(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = stringTable;
        this.buffer = new StructuredBuffer(new Structure(
                field(NAME_ID, Structure.FieldType.U16),
                field(STATION_ID, Structure.FieldType.U16)), buffer);
    }

    /**
     * Returns the name of the platform.
     * @param id the index of the platform.
     * @return the name of the platform.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public String name(int id) {
        return stringTable.get(buffer.getU16(NAME_ID, id));
    }

    /**
     * Returns the index of the station to which the platform belongs
     * @param id the index of the platform.
     * @return the index of the station to which the platform belongs
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public int stationId(int id) {
        return buffer.getU16(STATION_ID, id);
    }

    /**
     * Returns the size of the indexed data.
     * @return the size of the indexed data.
     */
    @Override
    public int size() {
        return buffer.size();
    }
}
