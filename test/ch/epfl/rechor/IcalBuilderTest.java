package ch.epfl.rechor;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class IcalBuilderTest {

    @Test
    void addStringWorksWithNonTrivialDescription() {
        IcalBuilder a = new IcalBuilder();
        String expected = "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19) trajet à pied (3 min\n"
                + " ) 16h26.";


        String actual = a.add(IcalBuilder.Name.DESCRIPTION,"16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19) trajet à pied (3 min) 16h26.").build();


        assertEquals(expected, actual);

    }

    @Test
    void testAddDate() {


        IcalBuilder builder2 = new IcalBuilder();
        LocalDateTime next = LocalDateTime.of(01, 01, 01, 01, 01, 01);
        builder2.add(IcalBuilder.Name.SUMMARY, next);
        assertEquals("\nSUMMARY:00010101T010101", builder2.build());
    }

    @Test
    void testAddNonTrivialDate() {
        IcalBuilder builder = new IcalBuilder();

        LocalDateTime now = LocalDateTime.of(2025, 12, 12, 12, 12, 12);
        builder.add(IcalBuilder.Name.SUMMARY,now);
        assertEquals("\nSUMMARY:"+20251212+"T"+121212,builder.build());
    }

    @Test
    void begin() {
        IcalBuilder builder = new IcalBuilder();
        builder.begin(IcalBuilder.Component.VEVENT);
        assertThrows(IllegalArgumentException.class, ()->builder.build());
    }

    @Test
    void end() {

    }

    @Test
    void build() {
        IcalBuilder builder = new IcalBuilder();
        builder.begin(IcalBuilder.Component.VEVENT);
        builder.add(IcalBuilder.Name.DESCRIPTION,"16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19) trajet à pied (3 min) 16h26.");
        LocalDateTime next = LocalDateTime.of(2001, 11, 01, 01, 59, 37);
        builder.add(IcalBuilder.Name.SUMMARY,next);
        builder.end();
        String expected = "\n"+"BEGIN:VEVENT"+"DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19) trajet à pied (3 min\n"
                + " ) 16h26."+"\nSUMMARY:20011101T015937"+"\nEND:VEVENT";
        assertEquals(expected, builder.build());


        IcalBuilder builder2 = new IcalBuilder();
        builder2.begin(IcalBuilder.Component.VEVENT);
        builder2.add(IcalBuilder.Name.DESCRIPTION,"16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19) trajet à pied (3 min) 16h26.");
        LocalDateTime next2= LocalDateTime.of(2001, 11, 01, 01, 59, 37);
        builder2.add(IcalBuilder.Name.SUMMARY,next2);

        assertThrows(IllegalArgumentException.class, () ->{builder2.build();});


    }
}