package ch.epfl.rechor.timetable.mapped;


/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import ch.epfl.rechor.Preconditions;

import java.nio.ByteBuffer;

public class StructuredBuffer {
    private ByteBuffer buffer;
    private Structure structure;

    public StructuredBuffer(Structure structure, ByteBuffer buffer){
        Preconditions.checkArgument(buffer.capacity() % structure.totalSize()  == 0);
        this.buffer = buffer.duplicate();
        this.structure = structure;

    }
    int size(){
        return buffer.capacity()/structure.totalSize();
    }
    int getU8(int fieldIndex, int elementIndex){
        int offset = structure.offset(fieldIndex, elementIndex);
        return Byte.toUnsignedInt(buffer.get(offset));
    }
    int getU16(int fieldIndex, int elementIndex){
        int offset = structure.offset(fieldIndex, elementIndex);
        return Short.toUnsignedInt(buffer.getShort(offset));
    }
    int getS32(int fieldIndex, int elementIndex){
        int offset = structure.offset(fieldIndex, elementIndex);
        return buffer.getInt(offset);
    }


}
