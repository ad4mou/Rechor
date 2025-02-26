package OtherTests;

import ch.epfl.rechor.IcalBuilder;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;


class PogIcalBuilderTest {
    @Test
    void IcalBuilderTestOnNonTrivialInput() {
        LocalDateTime dtstamp = LocalDateTime.of(2025, 2, 16, 18, 27, 50);
        LocalDateTime dtstart = LocalDateTime.of(2025, 2, 18, 16, 13, 0);
        LocalDateTime dtend = LocalDateTime.of(2025, 2, 18, 17, 57, 0);

        IcalBuilder icb = new IcalBuilder();
        icb.begin(IcalBuilder.Component.VCALENDAR)
                .add(IcalBuilder.Name.VERSION, "2.0")
                .add(IcalBuilder.Name.PRODID, "ReCHor")
                .begin(IcalBuilder.Component.VEVENT)
                .add(IcalBuilder.Name.UID, "bbff399f-d276-4052-8798-9c2f227353de")
                .add(IcalBuilder.Name.DTSTAMP, dtstamp)
                .add(IcalBuilder.Name.SUMMARY, "Ecublens VD, EPFL → Gruyères")
                .add(IcalBuilder.Name.DTSTART, dtstart)
                .add(IcalBuilder.Name.DTEND, dtend)
                .add(IcalBuilder.Name.DESCRIPTION, "16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\\ntrajet à pied (3 min)\\n16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\\nchangement (5 min)\\n16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)\\nchangement (3 min)\\n17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)\\nchangement (3 min)\\n17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)")
                .end().end();

        System.out.println(icb.build());

        String expectedIcb = "BEGIN:VCALENDAR\r\n" +
                "VERSION:2.0\r\n" +
                "PRODID:ReCHor\r\n" +
                "BEGIN:VEVENT\r\n" +
                "UID:bbff399f-d276-4052-8798-9c2f227353de\r\n" +
                "DTSTAMP:20250216T182750\r\n" +
                "SUMMARY:Ecublens VD, EPFL → Gruyères\r\n" +
                "DTSTART:20250218T161300\r\n" +
                "DTEND:20250218T175700\r\n" +
                "DESCRIPTION:16h13 Ecublens VD, EPFL → Renens VD, gare (arr. 16h19)\\ntrajet \r\n" +
                " à pied (3 min)\\n16h26 Renens VD (voie 4) → Lausanne (arr. 16h33 voie 5)\\nc\r\n" +
                " hangement (5 min)\\n16h40 Lausanne (voie 1) → Romont FR (arr. 17h13 voie 2)\r\n" +
                " \\nchangement (3 min)\\n17h22 Romont FR (voie 1) → Bulle (arr. 17h41 voie 2)\r\n" +
                " \\nchangement (3 min)\\n17h50 Bulle (voie 4) → Gruyères (arr. 17h57 voie 2)\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n";

        System.out.println(expectedIcb);

        System.out.println(expectedIcb.equals(icb.build()));
        assertEquals(expectedIcb, icb.build());
    }

    @Test
    void IcalBuilderBuildOnEmptyComponents(){
        IcalBuilder icb = new IcalBuilder();

        assertThrows(IllegalArgumentException.class, ()->{
            icb.begin(IcalBuilder.Component.VCALENDAR);
            icb.build();
        });
    }

    @Test
    void IcalBuilderBuildOnEmptyComponentsWithMultipleBegin(){
        IcalBuilder icb = new IcalBuilder();

        assertThrows(IllegalArgumentException.class, ()->{
            icb.begin(IcalBuilder.Component.VCALENDAR);
            icb.begin(IcalBuilder.Component.VCALENDAR);
            icb.begin(IcalBuilder.Component.VCALENDAR);
            icb.end();
            icb.end();
            icb.build();
        });
    }

    @Test
    void IcalBuilderEndOnNonBeginBuild(){
        IcalBuilder icb = new IcalBuilder();

        assertThrows(IllegalArgumentException.class, ()->{
            icb.end();
        });
    }

    @Test
    void IcalBuilderEndOnNonBeginBuild2(){
        IcalBuilder icb = new IcalBuilder();

        assertThrows(IllegalArgumentException.class, ()->{
            icb.begin(IcalBuilder.Component.VCALENDAR);
            icb.begin(IcalBuilder.Component.VCALENDAR);
            icb.begin(IcalBuilder.Component.VCALENDAR);
            icb.end();
            icb.end();
            icb.end();
            icb.end();
        });
    }

    @Test
    void IcalBuilderAddUID(){
        String expectedOutput = "UID:dolor sit amet, consectetur adipiscing elit\r\n";

        IcalBuilder icb = new IcalBuilder();
        icb.add(IcalBuilder.Name.UID, "dolor sit amet, consectetur adipiscing elit");

        assertEquals(expectedOutput,icb.build());
    }

    @Test
    void IcalBuilderFoldLineThroughAddUID(){
        String expectedOutput = "UID:Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod\r\n" +
                "  tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veni\r\n" +
                " am\r\n";

        IcalBuilder icb = new IcalBuilder();
        icb.add(IcalBuilder.Name.UID, "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam");

        assertEquals(expectedOutput,icb.build());
    }
    @Test
    void IcalBuilderFoldLineThroughAddUID75Char(){
        String expectedOutput = "UID:Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod\r\n";

        IcalBuilder icb = new IcalBuilder();
        icb.add(IcalBuilder.Name.UID, "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod");

        assertEquals(expectedOutput,icb.build());
    }

    @Test
    void IcalBuilderAddValue(){
        String expectedOutput = "BEGIN:abc\r\n" +
                "END:abc\r\n" +
                "PRODID:abc\r\n" +
                "VERSION:abc\r\n" +
                "UID:abc\r\n" +
                "DTSTAMP:abc\r\n" +
                "DTSTART:abc\r\n" +
                "DTEND:abc\r\n" +
                "SUMMARY:abc\r\n" +
                "DESCRIPTION:abc\r\n";

        IcalBuilder icb = new IcalBuilder();
        icb.add(IcalBuilder.Name.BEGIN,"abc");
        icb.add(IcalBuilder.Name.END,"abc");
        icb.add(IcalBuilder.Name.PRODID,"abc");
        icb.add(IcalBuilder.Name.VERSION,"abc");
        icb.add(IcalBuilder.Name.UID,"abc");
        icb.add(IcalBuilder.Name.DTSTAMP,"abc");
        icb.add(IcalBuilder.Name.DTSTART,"abc");
        icb.add(IcalBuilder.Name.DTEND,"abc");
        icb.add(IcalBuilder.Name.SUMMARY,"abc");
        icb.add(IcalBuilder.Name.DESCRIPTION,"abc");

        assertEquals(expectedOutput,icb.build());
    }
    @Test
    void IcalBuilderAddTime(){
        String expectedOutput = "BEGIN:20070301T091723\r\n" +
                "END:20070301T091723\r\n" +
                "PRODID:20070301T091723\r\n" +
                "VERSION:20070301T091723\r\n" +
                "UID:20070301T091723\r\n" +
                "DTSTAMP:20070301T091723\r\n" +
                "DTSTART:20070301T091723\r\n" +
                "DTEND:20070301T091723\r\n" +
                "SUMMARY:20070301T091723\r\n" +
                "DESCRIPTION:20070301T091723\r\n";

        LocalDateTime dt = LocalDateTime.of(2007, 3, 1, 9, 17, 23);

        IcalBuilder icb = new IcalBuilder();
        icb.add(IcalBuilder.Name.BEGIN,dt);
        icb.add(IcalBuilder.Name.END, dt);
        icb.add(IcalBuilder.Name.PRODID,dt);
        icb.add(IcalBuilder.Name.VERSION,dt);
        icb.add(IcalBuilder.Name.UID,dt);
        icb.add(IcalBuilder.Name.DTSTAMP,dt);
        icb.add(IcalBuilder.Name.DTSTART,dt);
        icb.add(IcalBuilder.Name.DTEND,dt);
        icb.add(IcalBuilder.Name.SUMMARY,dt);
        icb.add(IcalBuilder.Name.DESCRIPTION,dt);

        assertEquals(expectedOutput,icb.build());
    }
    @Test
    void IcalBuilderBeginComponent(){
        String expectedOutput = "BEGIN:VEVENT\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "BEGIN:VEVENT\r\n" +
                "BEGIN:VEVENT\r\n" +
                "BEGIN:VCALENDAR\r\n" +
                "END:VCALENDAR\r\n" +
                "END:VEVENT\r\n" +
                "END:VEVENT\r\n" +
                "END:VCALENDAR\r\n" +
                "END:VEVENT\r\n";


        IcalBuilder icb = new IcalBuilder();
        icb.begin(IcalBuilder.Component.VEVENT);
        icb.begin(IcalBuilder.Component.VCALENDAR);
        icb.begin(IcalBuilder.Component.VEVENT);
        icb.begin(IcalBuilder.Component.VEVENT);
        icb.begin(IcalBuilder.Component.VCALENDAR);
        icb.end();
        icb.end();
        icb.end();
        icb.end();
        icb.end();


        assertEquals(expectedOutput,icb.build());
    }


}
