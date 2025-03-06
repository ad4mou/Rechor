package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.timetable.Stations;

import java.nio.ByteBuffer;
import java.util.List;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public final class BufferedStations implements Stations {
    static final int STATION_ID = 0;
    static final int ALIAS_ID = 1;
    static final int STATION_NAME_ID = 2;
    static final int LATITUDE = 3;
    static final int LONGITUDE = 4;
    static final double SCALE = Math.scalb( 360,-32);
    private List<String> stringTable;
    private StructuredBuffer buffer;

    BufferedStations(List<String> stringTable, ByteBuffer buffer) {
        this.stringTable = stringTable;
        Structure st = new Structure(
                new Structure.Field(0, Structure.FieldType.U16),
                new Structure.Field(1, Structure.FieldType.U16),
                new Structure.Field(2, Structure.FieldType.U16),
                new Structure.Field(3, Structure.FieldType.S32),
                new Structure.Field(4, Structure.FieldType.S32));
        this.buffer = new StructuredBuffer(st, buffer);
    }

    /**
     * @param id the index of the station.
     * @return the name of the station for the given index
     * @throws IndexOutOfBoundsException if id is invalid.
     */
    @Override
    public String name(int id) {
        return stringTable.get(buffer.getU16(STATION_NAME_ID, id));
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
        return buffer.getS32(LONGITUDE, id) * SCALE;
    }

    /**
     * @param id the index of the station.
     * @return the latitude of the station
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public double latitude(int id) {
        return buffer.getS32(LATITUDE, id) * SCALE;    }

    /**
     * @return the size of the indexed data.
     */
    @Override
    public int size() {
        return buffer.size();
    }
}
