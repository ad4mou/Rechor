package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Preconditions;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public class Structure {
    private int size;
    private  Field[] fields;
    public Structure(Field... fields){
        Preconditions.checkArgument(fields.length > 0 && fields[0].index==0);
        this.fields = fields;
        for (int i = 0; i < fields.length; i++) {
            Preconditions.checkArgument(fields[i].index==i);
        }
    }
    public enum FieldType{
        U8,
        U16,
        S32;
    }
    public record Field(int index, FieldType type) {
        public Field {
            if (type==null) throw new NullPointerException();
        }
    }
    public static Field field(int index, FieldType type) {
        return new Field(index, type);
    }

    int totalSize(){
        return size;
    }
    int offset(int fieldIndex, int elementIndex){
        return 3;
    }
}
