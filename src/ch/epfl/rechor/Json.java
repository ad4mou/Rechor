package ch.epfl.rechor;


/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

public sealed interface Json {

    record JArray(List<Json> list) implements Json{
        @Override
        public String toString() {
            StringJoiner sj = new StringJoiner(",","[","]");
            for (int i = 0; i < list.size(); i++)
                sj.add(list.get(i).toString());
            return sj.toString();
        }
    }
    record JObject(Map<Json, String> map) implements Json{
        @Override
        public String toString() {
            StringJoiner sj = new StringJoiner(",","{","}");
            map.forEach(( k, v) -> sj.add(k.toString() + ":"+ v));
            return sj.toString();
        }
    }
    record JString(String stringJson) implements Json{
        @Override
        public String toString() {
            return stringJson;
        }
    }
    record JNumber(double doubleJson) implements Json{
        @Override
        public String toString() {
            return String.valueOf(doubleJson);
        }
    }
}
