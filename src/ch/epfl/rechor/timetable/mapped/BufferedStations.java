package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Stations;

import java.nio.ByteBuffer;
import java.text.DecimalFormat;
import java.util.List;

import static ch.epfl.rechor.timetable.mapped.Structure.field;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */


/**
 * represents a flattened stations table
 */
public final class BufferedStations implements Stations {
    static final int NAME_ID = 0;
    static final int LON = 1;
    static final int LAT = 2;
    public static final double SCALE = Math.scalb( 360,-32);
    private final List<String> stringTable;
    private final StructuredBuffer buffer;

    /**
     * creates a stations table
     * @param stringTable the List of Strings used to find the values referenced in the data
     * @param buffer the bytes table containing all the data
     */
    public BufferedStations(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = List.copyOf(stringTable);


        this.buffer = new StructuredBuffer(new Structure(
                        field(NAME_ID, Structure.FieldType.U16),
                        field(LON, Structure.FieldType.S32),
                        field(LAT, Structure.FieldType.S32)), buffer);
    }

    /**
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
        //return (Math.round(buffer.getS32(LON, id) * SCALE*1000000)/1000000.0);
        return buffer.getS32(LON, id) * SCALE;
    }

    /**
     * @param id the index of the station.
     * @return the latitude of the station
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public double latitude(int id) {
        //return (Math.round(buffer.getS32(LAT, id) * SCALE*1000000)/1000000.0);
        return buffer.getS32(LAT, id) * SCALE;
    }

    /**
     * @return the size of the indexed data.
     */
    @Override
    public int size() {
        return buffer.size();
    }
}
