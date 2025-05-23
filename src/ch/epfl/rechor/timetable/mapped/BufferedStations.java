package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Stations;

import java.nio.ByteBuffer;
import java.util.List;

import static ch.epfl.rechor.timetable.mapped.Structure.field;

/**
 * represents a flattened stations table
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public final class BufferedStations implements Stations {
    private static final int NAME_ID = 0;
    private static final int LON = 1;
    private static final int LAT = 2;
    private static final double SCALE = Math.scalb(360, -32);
    private final List<String> stringTable;
    private final StructuredBuffer buffer;

    /**
     * creates a table of stations
     * @param stringTable the List of Strings used to find the values referenced in the data
     * @param buffer      the byte table containing all the data
     */
    public BufferedStations(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = stringTable;

        this.buffer = new StructuredBuffer(new Structure(
                field(NAME_ID, Structure.FieldType.U16),
                field(LON, Structure.FieldType.S32),
                field(LAT, Structure.FieldType.S32)), buffer);
    }

    /**
     * Returns the name of the station for the given index
     * @param id the index of the station.
     * @return the name of the station for the given index
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    @Override
    public String name(int id) {
        return stringTable.get(buffer.getU16(NAME_ID, id));
    }

    /**
     * Returns the longitude, in degrees, of the station for the given index.
     *
     * @param id the index of the station.
     * @return the longitude of the station
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public double longitude(int id) {
        return buffer.getS32(LON, id) * SCALE;
    }

    /**
     * Returns the latitude, in degrees, of the station for the given index.
     * @param id the index of the station.
     * @return the latitude of the station
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public double latitude(int id) {
        return buffer.getS32(LAT, id) * SCALE;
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
