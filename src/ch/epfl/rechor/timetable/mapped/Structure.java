package ch.epfl.rechor.timetable.mapped;

import ch.epfl.rechor.Preconditions;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public class Structure {
    private int size;
    private int sizeTot;
    private  Field[] fields;
    private int[] tabOffset;
    public Structure(Field... fields){
        Preconditions.checkArgument(fields.length > 0 && fields[0].index==0);
        this.fields = fields;
        this.tabOffset = new int[fields.length];
        for (int i = 0; i < fields.length; i++) {
            Preconditions.checkArgument(fields[i].index==i);
            tabOffset[i] = size;
            size += FieldType.size(fields[i].type());
        }
        sizeTot = size;
    }
    public enum FieldType{
        U8,
        U16,
        S32;
        static int size(FieldType type){
            switch (type){
                case U8:
                    return 1;
                case U16:
                    return 2;
                case S32:
                    return 4;
            }
            return 0;
        }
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
        return sizeTot;
    }
    int offset(int fieldIndex, int elementIndex){
        return tabOffset[fieldIndex]* elementIndex +elementIndex ;
    }
}
