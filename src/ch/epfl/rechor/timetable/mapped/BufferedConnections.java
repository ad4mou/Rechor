package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.timetable.Connections;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.S32;
import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.field;


/**
 * represents a flattened connections table
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public final class BufferedConnections implements Connections {
    private static final int DEP_STOP_ID = 0;
    private static final int DEP_MINUTES = 1;
    private static final int ARR_STOP_ID = 2;
    private static final int ARR_MINUTES = 3;
    private static final int TRIP_POS_ID = 4;

    private final StructuredBuffer connections;
    private final IntBuffer nextConnections;

    /**
     * creates a connections table
     * @param buffer     the byte table containing all the data for the connections themselves
     * @param succBuffer the byte table containing all the data about the next connection of each
     *                   connection
     */

    public BufferedConnections(ByteBuffer buffer, ByteBuffer succBuffer) {
        connections = new StructuredBuffer(new Structure(field(DEP_STOP_ID, U16),
                field(DEP_MINUTES, U16),
                field(ARR_STOP_ID, U16),
                field(ARR_MINUTES, U16),
                field(TRIP_POS_ID, S32)), buffer);

        nextConnections = succBuffer.asIntBuffer();
    }

    /**
     * Returns the index of the departure stop.
     * @param id the index of the connection.
     * @return the index of the departure stop.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public int depStopId(int id) {
        return connections.getU16(DEP_STOP_ID, id);
    }

    /**
     * Returns the departure time of the given connection
     * @param id the index of the connection.
     * @return the departure time of the given connection
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public int depMins(int id) {
        return connections.getU16(DEP_MINUTES, id);
    }

    /**
     * Returns the index of the arrival stop of the connection
     * @param id the index of the connection
     * @return the index of the arrival stop of the connection
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    @Override
    public int arrStopId(int id) {
        return connections.getU16(ARR_STOP_ID, id);
    }

    /**
     * Returns the arrival time of the connection
     * @param id the index of the connection
     * @return the arrival time of the connection
     * @throws IndexOutOfBoundsException if the index is invalid
     */
    @Override
    public int arrMins(int id) {
        return connections.getU16(ARR_MINUTES, id);
    }

    /**
     * Returns the index of the trip to which the connection belongs
     * @param id the index of the connection.
     * @return the index of the trip to which the connection belongs
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public int tripId(int id) {
        return Bits32_24_8.unpack24(connections.getS32(TRIP_POS_ID, id));
    }

    /**
     * Returns the position of the given connection within its trip.
     * @param id the index of the connection
     * @return the position of the given connection within its trip.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public int tripPos(int id) {
        return Bits32_24_8.unpack8(connections.getS32(TRIP_POS_ID, id));
    }

    /**
     * Returns the index of the next connection in the trip.
     * @param id the index of the connection.
     * @return the index of the next connection in the trip.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public int nextConnectionId(int id) {
        return nextConnections.get(id);
    }

    /**
     * Returns the size of the indexed data.
     * @return the size of the indexed data.
     */
    @Override
    public int size() {
        return connections.size();
    }
}
