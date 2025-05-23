package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Trips;

import java.nio.ByteBuffer;
import java.util.List;

import static ch.epfl.rechor.timetable.mapped.Structure.field;

/**
 * represents a flattened table for the different trips
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public final class BufferedTrips implements Trips {

    private static final int ROUTE_ID = 0;
    private static final int DESTINATION_ID = 1;
    private final List<String> stringTable;
    private final StructuredBuffer buffer;

    /**
     * creates a table with all the different trips
     * @param stringTable the List of Strings used to find the values referenced in the data
     * @param buffer      the bytes table containing all the data
     */
    public BufferedTrips(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = stringTable;
        this.buffer = new StructuredBuffer(new Structure(
                field(ROUTE_ID, Structure.FieldType.U16),
                field(DESTINATION_ID, Structure.FieldType.U16)), buffer);
    }

    /**
     * Returns the index of the corresponding route
     * @param id the index of the trip.
     * @return the index of the corresponding route
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public int routeId(int id) {
        return buffer.getU16(ROUTE_ID, id);
    }

    /**
     * Returns the name of the final destination for the given trip
     * @param id the index of the trip.
     * @return the name of the final destination for the given trip
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public String destination(int id) {
        return stringTable.get(buffer.getU16(DESTINATION_ID, id));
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
