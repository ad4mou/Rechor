package ch.epfl.rechor.timetable.mapped;


/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import ch.epfl.rechor.Bits32_24_8;
import ch.epfl.rechor.PackedRange;
import ch.epfl.rechor.journey.PackedCriteria;
import ch.epfl.rechor.timetable.Transfers;

import java.nio.ByteBuffer;
import java.util.NoSuchElementException;

import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U16;
import static ch.epfl.rechor.timetable.mapped.Structure.FieldType.U8;
import static ch.epfl.rechor.timetable.mapped.Structure.field;

/**
 * represents flattened transfers table
 */
public final class BufferedTransfers implements Transfers {
    private static final int DEP_STATION_ID = 0;
    private static final int ARR_STATION_ID = 1;
    private static final int TRANSFER_MINUTES = 2;

    private final StructuredBuffer buffer;
    private final int[] arrivingAt;

    /**
     * creates a transfers table
     * @param buffer the bytes table containing all the data
     */
    public BufferedTransfers(ByteBuffer buffer){
        this.buffer = new StructuredBuffer(new Structure(field(DEP_STATION_ID, U16),
                            field(ARR_STATION_ID, U16), field(TRANSFER_MINUTES, U8)), buffer);

        int max = 0;
        for( int i =0; i<this.buffer.size(); i++){
            max = Math.max(max, this.buffer.getU16(ARR_STATION_ID, i));
        }

        arrivingAt = new int[max + 1];
        //temporary, not sure about this
        int currentStationId = 0;
        if (this.buffer.size() !=0)  currentStationId = this.buffer.getU16(ARR_STATION_ID, 0);
        int first = 0;

        for (int j = 1; j < this.buffer.size(); j++){
            if (currentStationId != this.buffer.getU16(ARR_STATION_ID, j)){
                arrivingAt[currentStationId] = PackedRange.pack(first, j);
                currentStationId = this.buffer.getU16(ARR_STATION_ID, j);
                first = j;
            }
        }
        //add the last interval
        arrivingAt[currentStationId] = PackedRange.pack(first, this.buffer.size());





    }

    /**
     * @param id the index of the transfer.
     * @return the index of the departure station for the given transfer
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public int depStationId(int id) {
        return buffer.getU16(DEP_STATION_ID, id);
    }

    /**
     * @param id the index of the transfer.
     * @return the number of minutes of the transfer.
     * @throws IndexOutOfBoundsException if the index is invalid.
     */
    @Override
    public int minutes(int id) {
        return buffer.getU8(TRANSFER_MINUTES, id);
    }

    /**
     * @param stationId the index of the arrival station.
     * @return the packed interval of all changes indexes of which the given station is the destination
     * @throws IndexOutOfBoundsException if stationId is invalid.
     */
    @Override
    public int arrivingAt(int stationId) {
        return arrivingAt[stationId];
    }

    /**
     * @param depStationId the index of the departure station.
     * @param arrStationId the index of the arrival station.
     * @return the number of minutes between the departure and arrival stations.
     * @throws IndexOutOfBoundsException if any of the indexes are invalid.
     * @throws NoSuchElementException    if no change is possible.
     */
    @Override
    public int minutesBetween(int depStationId, int arrStationId) {
        for (int i = PackedRange.startInclusive(arrivingAt(arrStationId)); i< PackedRange.endExclusive(arrivingAt(arrStationId));i++){
            if (depStationId(i) == depStationId) {
                return minutes(i);
            }
        }
        throw new NoSuchElementException();
    }
    public int arrStationId(int id){ return buffer.getU16(ARR_STATION_ID, id);}
    public int[] getIntervalles() { return arrivingAt;}

    /**
     * @return the size of the indexed data.
     */
    @Override
    public int size() {
        return buffer.size();
    }
}
