package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.StationAliases;

import java.nio.ByteBuffer;
import java.util.List;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.field;

/**
 * represents a flattened station aliases table
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public final class BufferedStationAliases implements StationAliases {
    private static final int ALIAS_ID = 0;
    private static final int STATION_NAME_ID = 1;
    private final List<String> stringTable;
    private final StructuredBuffer buffer;

    /**
     * Creates a station aliases table
     * @param stringTable the List of Strings used to find the values referenced in the data
     * @param buffer      the byte table containing all the data
     */
    public BufferedStationAliases(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = stringTable;

        this.buffer = new StructuredBuffer(new Structure(
                field(ALIAS_ID, U16),
                field(STATION_NAME_ID, U16)), buffer);
    }

    /**
     * Returns the alias corresponding to the given index.
     * @param id the index of the alias.
     * @return the alias corresponding to the given index.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    public String alias(int id) {
        return stringTable.get(buffer.getU16(ALIAS_ID, id));
    }

    /**
     * Returns the station name corresponding to the alias
     * @param id the index of the alias
     * @return the station name corresponding to the alias
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    public String stationName(int id) {
        return stringTable.get(buffer.getU16(STATION_NAME_ID, id));
    }


    /**
     * Returns the size of the indexed data.
     * @return the size of the indexed data.
     */
    public int size() {
        return buffer.size();
    }

}
