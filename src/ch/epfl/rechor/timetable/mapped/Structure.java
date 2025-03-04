package ch.epfl.rechor.timetable.mapped;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public class Structure {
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
}
