package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.journey.Vehicle;
import ch.epfl.rechor.timetable.Routes;
import java.nio.ByteBuffer;
import java.util.List;
import static ch.epfl.rechor.timetable.mapped.Structure.field;


/**
 * represents a flattened routes table
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public final class BufferedRoutes implements Routes {
    private static final int NAME_ID = 0;
    private static final int KIND = 1;
    private final List<String> stringTable;
    private final StructuredBuffer buffer;

    /**
     * creates a routes table
     * @param stringTable the List of Strings used to find the values referenced in the data
     * @param buffer      the bytes table containing all the data
     */
    public BufferedRoutes(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = stringTable;
        this.buffer = new StructuredBuffer(new Structure(
                field(NAME_ID, Structure.FieldType.U16),
                field(KIND, Structure.FieldType.U8)), buffer);
    }

    /**
     * Returns the type of vehicle on this route
     * @param id the index of the route.
     * @return the type of vehicle on this route
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public Vehicle vehicle(int id) {
        return Vehicle.ALL.get(buffer.getU8(KIND, id));
    }

    /**
     * Returns the name of the route.
     * @param id the index of the route.
     * @return the name of the route.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public String name(int id) {
        return stringTable.get(buffer.getU16(NAME_ID, id));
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
