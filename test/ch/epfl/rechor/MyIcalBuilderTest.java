package ch.epfl.rechor;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MyIcalBuilderTest {


    @Test
    void addStringWorksWithShortDescription(){
        IcalBuilder a = new IcalBuilder();
        String expected = "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n";

        String actual = a.add(IcalBuilder.Name.SUMMARY, "Ecublens VD, EPFL → Gruyères").build();

        assertEquals(expected, actual);

    }


    @Test
    void addStringWorksWithLongDescription() {
        IcalBuilder a = new IcalBuilder();
        String expected = "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19) trajet à\r\n"
                            +"  pied (3 min) 16h26.\r\n";


        String actual = a.add(IcalBuilder.Name.DESCRIPTION,"16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19) trajet à pied (3 min) 16h26.").build();


        assertEquals(expected, actual);

    }

    @Test
    void addStringWorksWithVeryLongDescription(){
        IcalBuilder a = new IcalBuilder();
        String expected =
                "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\\ntrajet \r\n" +
                        " à pied (3 min)\\n16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\\nc\r\n" +
                " hangement (5 min)\\n16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)\r\n" +
                " \\nchangement (3 min)\\n17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)\r\n" +
                " \\nchangement (3 min)\\n17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)\r\n";


        String actual = a.add(IcalBuilder.Name.DESCRIPTION,
                "16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\\ntrajet" +
                        " à pied (3 min)\\n16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\\nc" +
                        "hangement (5 min)\\n16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)" +
                        "\\nchangement (3 min)\\n17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)" +
                        "\\nchangement (3 min)\\n17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)"
        ).build();


        assertEquals(expected, actual);
    }


    @Test
    void AddDateWorksWith0s() {
        IcalBuilder builder2 = new IcalBuilder();
        LocalDateTime next = LocalDateTime.of(01, 01, 01, 01, 01, 01);
        builder2.add(IcalBuilder.Name.SUMMARY, next);
        assertEquals("SUMMARY:00010101T010101\r\n", builder2.build());
    }

    @Test
    void AddDateWorksWithTrivialDate() {
        IcalBuilder builder = new IcalBuilder();

        LocalDateTime now = LocalDateTime.of(2025, 12, 12, 12, 12, 12);
        builder.add(IcalBuilder.Name.SUMMARY,now);
        assertEquals("SUMMARY:20251212T121212\r\n",builder.build());
    }

    @Test
    void beginWorks() {
        IcalBuilder builder = new IcalBuilder();
        builder.begin(IcalBuilder.Component.VEVENT);
        assertThrows(IllegalArgumentException.class, ()->builder.build());
    }

    @Test
    void endWorks() {
        IcalBuilder a = new IcalBuilder();
        a.begin(IcalBuilder.Component.VEVENT);
        a.add(IcalBuilder.Name.SUMMARY, "Ecublens VD, EPFL → Gruyères");
        a.end();
    }

    @Test
    void endThrowsException(){
        IcalBuilder a = new IcalBuilder();
        assertThrows(IllegalArgumentException.class, () ->{
            a.end();
        });
    }

    @Test
    void buildWorksWithSimpleEvent() {
        IcalBuilder builder = new IcalBuilder();
        builder.begin(IcalBuilder.Component.VEVENT);
        builder.add(IcalBuilder.Name.DESCRIPTION,"16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19) trajet à pied (3 min) 16h26.");
        LocalDateTime next = LocalDateTime.of(2001, 11, 01, 01, 59, 37);
        builder.add(IcalBuilder.Name.SUMMARY,next);
        builder.end();
        String expected = "BEGIN:VEVENT\r\nDESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19) trajet à\r\n  pied (3 min"
                + ") 16h26."+"\r\nSUMMARY:20011101T015937"+"\r\nEND:VEVENT\r\n";
        assertEquals(expected, builder.build());

    }

    @Test
    void buildWorksWithFullEvent(){
        String expected =
                "BEGIN:VCALENDAR\r\n"
        + "VERSION:2.0\r\n"
        + "PRODID:ReCHor\r\n"
        + "BEGIN:VEVENT\r\n"
        + "UID:bbff399f-d276-4052-8798-9c2f227353de\r\n"
        + "DTSTAMP:20250216T182750\r\n"
        + "DTSTART:20250218T161300\r\n"
        + "DTEND:20250218T175700\r\n"
        + "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n"
        + "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\\ntrajet \r\n"
        + " à pied (3 min)\\n16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\\nc\r\n"
        + " hangement (5 min)\\n16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)\r\n"
        + " \\nchangement (3 min)\\n17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)\r\n"
        + " \\nchangement (3 min)\\n17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)\r\n"
        +  "END:VEVENT\r\n"
        + "END:VCALENDAR\r\n";

        IcalBuilder event = new IcalBuilder();
        event.begin(IcalBuilder.Component.VCALENDAR);
        event.add(IcalBuilder.Name.VERSION, "2.0");
        event.add(IcalBuilder.Name.PRODID, "ReCHor");
        event.begin(IcalBuilder.Component.VEVENT);
        event.add(IcalBuilder.Name.UID, "bbff399f-d276-4052-8798-9c2f227353de");
        event.add(IcalBuilder.Name.DTSTAMP, LocalDateTime.of(2025,02,16,18,27,50));
        event.add(IcalBuilder.Name.DTSTART, LocalDateTime.of(2025,02,18,16,13,0));
        event.add(IcalBuilder.Name.DTEND, LocalDateTime.of(2025,02,18,17,57,0));
        event.add(IcalBuilder.Name.SUMMARY, "Ecublens VD, EPFL → Gruyères");
        event.add(IcalBuilder.Name.DESCRIPTION,
                "16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\\ntrajet" +
                        " à pied (3 min)\\n16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\\nc" +
                        "hangement (5 min)\\n16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)" +
                        "\\nchangement (3 min)\\n17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)" +
                        "\\nchangement (3 min)\\n17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)"
                );
        event.end();
        event.end();
        assertEquals(expected, event.build());
    }


    @Test
    void buildThrowsException(){
        IcalBuilder builder2 = new IcalBuilder();
        builder2.begin(IcalBuilder.Component.VEVENT);
        builder2.add(IcalBuilder.Name.DESCRIPTION,"16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19) trajet à pied (3 min) 16h26.");
        LocalDateTime next2= LocalDateTime.of(2001, 11, 01, 01, 59, 37);
        builder2.add(IcalBuilder.Name.SUMMARY,next2);

        assertThrows(IllegalArgumentException.class, () ->{builder2.build();});
    }


}