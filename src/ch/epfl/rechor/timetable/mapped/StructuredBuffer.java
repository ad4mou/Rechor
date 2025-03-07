package ch.epfl.rechor.timetable.mapped;


/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import ch.epfl.rechor.Preconditions;

import java.nio.ByteBuffer;

public class StructuredBuffer {
    private final ByteBuffer buffer;
    private final Structure structure;

    public StructuredBuffer(Structure structure, ByteBuffer buffer){
        Preconditions.checkArgument(buffer.capacity() % structure.totalSize()  == 0);
        this.buffer = buffer.duplicate();
        this.structure = structure;

    }
    int size(){
        return buffer.capacity()/structure.totalSize();
    }



    int getU8(int fieldIndex, int elementIndex){
        //Faut Check si les index sont valides ou pas ?
        return Byte.toUnsignedInt(buffer.get(structure.offset(fieldIndex, elementIndex)));
    }

    int getU16(int fieldIndex, int elementIndex){
        return Short.toUnsignedInt(buffer.getShort(structure.offset(fieldIndex, elementIndex)));
    }

    int getS32(int fieldIndex, int elementIndex){
        return buffer.getInt(structure.offset(fieldIndex, elementIndex));
    }



}
