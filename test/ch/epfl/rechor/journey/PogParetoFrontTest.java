package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.function.LongConsumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class PogParetoFrontTest {

    private static final int ITERATIONS = 10;

    String toString(ParetoFront pf) {
        StringBuilder sb = new StringBuilder();

        pf.forEach(value -> sb.append(value).append("/"));

        return sb.toString();
    }

    @Test
    void ParetoFrontEmptyIsEmpty() {
        ParetoFront pf = ParetoFront.EMPTY;

        assertEquals(0, pf.size());
    }

    @Test
    void ParetoFrontThrowsGetEmpty() {
        ParetoFront pf = ParetoFront.EMPTY;

        assertThrows(NoSuchElementException.class, () -> {
            pf.get(69, 69);
        });
    }

    @Test
    void ParetoFrontDoesNotThrowForEachEmpty() {
        ParetoFront pf = ParetoFront.EMPTY;
        LongConsumer lc = v -> System.out.println(v);

        assertDoesNotThrow(() -> pf.forEach(lc));
    }

    @Test
    void ParetoFrontForEachDoesNothingOnEmpty() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();
        StringBuilder s = new StringBuilder();

        pfb.forEach(value -> s.append("amogus"));
        pfb.build().forEach(value -> s.append("amogus"));

        assertEquals("", s.toString());
    }

    @Test
    void ParetoFrontBuilderStartsEmpty() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        assertTrue(pfb.isEmpty());
    }

    @Test
    void ParetoFrontBuilderBuildsEmpty() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();
        ParetoFront pf = pfb.build();

        assertEquals(0, pf.size());
        assertEquals(0, pf.size());
    }

    @Test
    void ParetoFrontBuilderThrowsGetEmpty() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();
        ParetoFront pf = pfb.build();

        assertThrows(NoSuchElementException.class, () -> pf.get(420, 42));
    }

    @Test
    void ParetoFrontBuilderDoesNotThrowForEachEmpty() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();
        ParetoFront pf = pfb.build();
        LongConsumer lc = v -> System.out.println(v);

        assertDoesNotThrow(() -> pf.forEach(lc));
    }

    @Test
    void ParetoFrontBuilderIsEmptyWorks() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();
        pfb.add(69, 69, 69);

        assertAll(
                () -> assertFalse(pfb.isEmpty()),
                () -> assertTrue(pfb.clear().isEmpty())
        );
    }

    @Test
    void ParetoFrontBuilderSingleClear() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();
        pfb.add(PackedCriteria.pack(420, 42, 420420));
        pfb.clear();

        ParetoFront pf = pfb.build();

        assertEquals(0, pf.size());
    }

    @Test
    void ParetoFrontBuilderSingleAddGetSizeThrows() {
        int arrMins = 500;
        int changes = 2;
        int payload = 1234;
        long expected = PackedCriteria.pack(arrMins, changes, payload);
        ParetoFront.Builder pfb = new ParetoFront.Builder();
        pfb.add(expected);

        ParetoFront pf = pfb.build();
        long actual = pf.get(arrMins, changes);


        assertAll(
                () -> assertEquals(expected, actual),
                () -> assertEquals(1, pf.size()),
                () -> assertThrows(NoSuchElementException.class, () -> pf.get(420, 42))
        );
    }

    // Example 2.4
    @Test
    void ParetoFrontBuilderExampleWorks() {
        long t1 = PackedCriteria.pack(8 * 60, 3, 69);
        long t2 = PackedCriteria.pack(8 * 60, 4, 420);
        long t3 = PackedCriteria.pack(8 * 60 + 1, 2, 666);
        long t4 = PackedCriteria.pack(8 * 60 + 2, 1, 42);
        long t5 = PackedCriteria.pack(8 * 60 + 3, 0, 1337);
        long t6 = PackedCriteria.pack(8 * 60 + 4, 1, 21347);

        ParetoFront.Builder pfb = new ParetoFront.Builder();
        pfb.add(t1);
        pfb.add(t2);
        pfb.add(t6);
        pfb.add(t3);
        pfb.add(t4);
        pfb.add(t5);

        ParetoFront pf = pfb.build();

        assertAll(
                () -> assertEquals(4, pf.size()),
                () -> assertEquals(t1, pf.get(8 * 60, 3)),
                () -> assertEquals(t3, pf.get(8 * 60 + 1, 2)),
                () -> assertEquals(t4, pf.get(8 * 60 + 2, 1)),
                () -> assertEquals(t5, pf.get(8 * 60 + 3, 0))
        );
    }

    @Test
    void ParetoFrontBuilderAddManyCriteria() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();
        StringBuilder s = new StringBuilder();
        Random rand = new Random();

        for (int i = 127; i >= 0; i--) {
            long c = PackedCriteria.pack(-i, i, rand.nextInt());
            pfb.add(c);
            s.append(c).append("/");
        }

        ParetoFront pf = pfb.build();

        assertAll(
                () -> assertEquals(128, pf.size()),
                () -> assertEquals(s.toString(), toString(pf))
        );
    }

    @Test
    void ParetoFrontBuilderAddManyCriteria2() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();
        StringBuilder s = new StringBuilder();
        Random rand = new Random();
        int[] p = new int[128];

        for (int i = 0; i < 127; i++) {
            p[i] = rand.nextInt();
        }

        for (int i = 127; i >= 0; i--) {
            long c = PackedCriteria.pack(-i, i, p[i]); // (-127, 127) -> (0, 0)
            long d = PackedCriteria.pack(i - 127, -i + 127, p[-i + 127]); // (0, 0) -> (-127, 127)
            pfb.add(d);
            s.append(c).append("/");
        }

        ParetoFront pf = pfb.build();

        assertAll(
//                () -> assertEquals(128, pf.size()),
                () -> assertEquals(s.toString(), toString(pf))
        );
    }

    @Test
    void ParetoFrontBuilderAddManyMoreCriteria() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();
        StringBuilder s = new StringBuilder();
        Random rand = new Random();

        for (int i = 2879; i >= -240; i--) {
            long c = PackedCriteria.pack(i, 69, rand.nextInt());
            c = PackedCriteria.withDepMins(c, i);
            pfb.add(c);
            s.append(c).append("/");
        }

        ParetoFront pf = pfb.build();

        assertAll(
                () -> assertEquals(3120, pf.size()),
                () -> assertEquals(s.toString(), toString(pf))
        );
    }

    @Test
    void ParetoFrontBuilderCannotAddDuplicates() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(69, 69, rand.nextInt());
            c = PackedCriteria.withDepMins(c, 69);

            pfb.add(c);
        }

        assertEquals(1, pfb.build().size());
    }

    @Test
    void ParetoFrontBuilderDoesNotReplaceDuplicate() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        pfb.add(69, 69, 420);

        ParetoFront expected = pfb.build();
        pfb.add(69, 69, 1337);

        assertEquals(toString(expected), toString(pfb.build()));
    }

    @RepeatedTest(ITERATIONS)
    void ParetoFrontBuilderOneDominatesAll() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();
        long c = PackedCriteria.pack(-240, 0, 1337);
        c = PackedCriteria.withDepMins(c, 2779);
        pfb.add(c);

        Random rand = new Random();

        for (int i = 0; i < 10000; i++) {
            long d = PackedCriteria.pack(rand.nextInt(-239, 2780), rand.nextInt(0, 128), rand.nextInt());
            d = PackedCriteria.withDepMins(d, rand.nextInt(-240, 2779));

            pfb.add(d);
        }

        ParetoFront pf = pfb.build();

        assertAll(
                () -> assertEquals(1, pf.size()),
                () -> assertEquals("2422936599525328185/", toString(pf))
        );
    }

    @RepeatedTest(ITERATIONS)
    void ParetoFrontBuilderOneDominatesAll2() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 10000; i++) {
            long d = PackedCriteria.pack(rand.nextInt(-239, 2780), rand.nextInt(0, 128), rand.nextInt());
            d = PackedCriteria.withDepMins(d, rand.nextInt(-240, 2779));

            pfb.add(d);
        }

        long c = PackedCriteria.pack(-240, 0, 1337);
        c = PackedCriteria.withDepMins(c, 2779);
        pfb.add(c);

        ParetoFront pf = pfb.build();

        assertAll(
                () -> assertEquals(1, pf.size()),
                () -> assertEquals("2422936599525328185/", toString(pf))
        );
    }

    @RepeatedTest(ITERATIONS)
    void ParetoFrontBuilderCopyConstructor() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(-240, 2780), rand.nextInt(0, 128), rand.nextInt());
            c = PackedCriteria.withDepMins(c, rand.nextInt(-240, 2780));

            pfb.add(c);
        }

        ParetoFront.Builder pfb2 = new ParetoFront.Builder(pfb);
        ParetoFront pf = pfb.build();
        ParetoFront pf2 = pfb2.build();

        assertAll(
                () -> assertEquals(pf.size(), pf2.size()),
                () -> assertEquals(toString(pf), toString(pf2))
        );
    }

    @Test
    void ParetoFrontBuilderCopyActuallyCopies() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();
        pfb.add(0, 69, 69);

        ParetoFront.Builder pfb2 = new ParetoFront.Builder(pfb);
        pfb2.add(-1, 70, 420);

        assertAll(
                () -> assertEquals(1, pfb.build().size()),
                () -> assertEquals(2, pfb2.build().size())
        );
    }

    @RepeatedTest(ITERATIONS)
    void ParetoFrontForEach() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();
        Random rand = new Random();
        StringBuilder s = new StringBuilder();

        for (int i = 127; i >= 0; i--) {
            int r = rand.nextInt();
            long c = PackedCriteria.pack(-i, i, r);
            s.append(c % 69);
            pfb.add(c);
        }

        String expected = s.toString();

        StringBuilder pfbs = new StringBuilder();
        StringBuilder pfs = new StringBuilder();

        pfb.forEach(val -> pfbs.append(val % 69));

        ParetoFront pf = pfb.build();

        pf.forEach(val -> pfs.append(val % 69));

        String pfbActual = pfbs.toString();
        String pfActual = pfs.toString();


        assertAll(
                () -> assertEquals(expected, pfbActual),
                () -> assertEquals(expected, pfActual)
        );
    }

    @RepeatedTest(ITERATIONS)
    void ParetoFrontBuilderBothAddEquivalent() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();
        ParetoFront.Builder pfb2 = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            int a = rand.nextInt(-240, 2780);
            int ch = rand.nextInt(0, 128);
            int p = rand.nextInt();

            long c = PackedCriteria.pack(a, ch, p);

            pfb.add(c);
            pfb2.add(a, ch, p);
        }

        assertEquals(toString(pfb.build()), toString(pfb2.build()));
    }

    @RepeatedTest(ITERATIONS)
    void ParetoFrontBuilderLexicalOrdering() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(-240, 2780), rand.nextInt(0, 128), rand.nextInt());
            c = PackedCriteria.withDepMins(c, rand.nextInt(-240, 2780));

            pfb.add(c);
        }

        ParetoFront pf = pfb.build();
        List<Long> tuples = new ArrayList<>();

        pf.forEach(val -> tuples.add(val));

        assertEquals(tuples.stream().sorted().toList(), tuples);
    }

    @Test
    void ParetoFrontBuilderAddAllToEmpty() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(-240, 2780), rand.nextInt(0, 128), rand.nextInt());
            c = PackedCriteria.withDepMins(c, rand.nextInt(-240, 2780));

            pfb.add(c);
        }

        ParetoFront expected = pfb.build();

        ParetoFront.Builder pfb2 = new ParetoFront.Builder();
        pfb2.addAll(pfb);

        assertEquals(toString(expected), toString(pfb2.build()));
    }

    @Test
    void ParetoFrontBuilderAddAllToEmptyWithoutDepMins() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(-240, 2780), rand.nextInt(0, 128), rand.nextInt());

            pfb.add(c);
        }

        ParetoFront expected = pfb.build();

        ParetoFront.Builder pfb2 = new ParetoFront.Builder();
        pfb2.addAll(pfb);

        assertEquals(toString(expected), toString(pfb2.build()));
    }

    @Test
    void ParetoFrontBuilderAddAllFromEmpty() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(-240, 2780), rand.nextInt(0, 128), rand.nextInt());
            c = PackedCriteria.withDepMins(c, rand.nextInt(-240, 2780));

            pfb.add(c);
        }

        ParetoFront expected = pfb.build();

        ParetoFront.Builder pfb2 = new ParetoFront.Builder();
        pfb.addAll(pfb2);

        assertEquals(toString(expected), toString(pfb.build()));
    }

    @Test
    void ParetoFrontBuilderAddAllFromEmptyWithoutDepMins() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(-240, 2780), rand.nextInt(0, 128), rand.nextInt());

            pfb.add(c);
        }

        ParetoFront expected = pfb.build();

        ParetoFront.Builder pfb2 = new ParetoFront.Builder();
        pfb.addAll(pfb2);

        assertEquals(toString(expected), toString(pfb.build()));
    }

    @Test
    void ParetoFrontBuilderIncompatibleTuplesThrow() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        pfb.add(69, 69, 69);

        long c = PackedCriteria.withDepMins(PackedCriteria.pack(420, 0, 420), 69);

        ParetoFront.Builder pfb2 = new ParetoFront.Builder();
        pfb2.add(c);

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> pfb.add(c)),
                () -> assertThrows(IllegalArgumentException.class, () -> pfb.addAll(pfb2)),
                () -> assertThrows(IllegalArgumentException.class, () -> pfb2.addAll(pfb)),
                () -> assertThrows(IllegalArgumentException.class, () -> pfb2.add(0, 420, 1337))
        );
    }

    @Test
    void ParetoFrontBuilderFullyDominatesEmpty() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(-240, 2780), rand.nextInt(0, 128), rand.nextInt());
            c = PackedCriteria.withDepMins(c, rand.nextInt(-240, 2780));

            pfb.add(c);
        }

        ParetoFront.Builder pfb2 = new ParetoFront.Builder();

        assertTrue(pfb.fullyDominates(pfb2, 69));
    }

    @Test
    void ParetoFrontBuilderEmptyFullyDominates() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(-240, 2780), rand.nextInt(0, 128), rand.nextInt());
            c = PackedCriteria.withDepMins(c, rand.nextInt(-240, 2780));

            pfb.add(c);
        }

        ParetoFront.Builder pfb2 = new ParetoFront.Builder();

        assertFalse(pfb2.fullyDominates(pfb, 69));
    }

    // https://edstem.org/eu/courses/1932/discussion/169499
    @Test
    void ParetoFrontBuilderEmptyFullyDominatesEmpty() {
        ParetoFront.Builder pfb1 = new ParetoFront.Builder();
        ParetoFront.Builder pfb2 = new ParetoFront.Builder();

        assertTrue(pfb1.fullyDominates(pfb2, 69));
    }

    @Test
    void ParetoFrontBuilderFullyDominatesWorks() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(1, 2780), 69, rand.nextInt());
            c = PackedCriteria.withDepMins(c, rand.nextInt(-240, 0));

            pfb.add(c);
        }

        ParetoFront.Builder pfb2 = new ParetoFront.Builder();
        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(-240, 0), 69, rand.nextInt());
            c = PackedCriteria.withDepMins(c, rand.nextInt(1, 2780));

            pfb2.add(c);
        }

        assertAll(
                () -> assertTrue(pfb2.fullyDominates(pfb, -69)),
                () -> assertFalse(pfb.fullyDominates(pfb2, 420))
        );
    }

    @RepeatedTest(ITERATIONS)
    void ParetoFrontBuilderFullyDominatesWorks2() {
        Random rand = new Random();

        ParetoFront.Builder pfb = new ParetoFront.Builder()
                .add(PackedCriteria.withDepMins(PackedCriteria.pack(0, 100, 69), 1000))
                .add(PackedCriteria.withDepMins(PackedCriteria.pack(1000, 0, 69), 1000))
                .add(PackedCriteria.withDepMins(PackedCriteria.pack(1000, 100, 69), 0));

        ParetoFront.Builder pfb2 = new ParetoFront.Builder();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(1111, 1500), rand.nextInt(101, 126), rand.nextInt());
            c = PackedCriteria.withDepMins(c, rand.nextInt(1, 999));

            pfb2.add(c);
        }

        assertTrue(pfb.fullyDominates(pfb2, 0));
    }


    @Test
    void ParetoFrontBuilderFullyDominatesOne() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(-240, 2780), rand.nextInt(0, 128), rand.nextInt());
            c = PackedCriteria.withDepMins(c, rand.nextInt(-240, 2780));

            pfb.add(c);
        }

        ParetoFront.Builder pfb2 = new ParetoFront.Builder();
        long c = PackedCriteria.pack(2779, 127, 1337);

        pfb2.add(c);

        ParetoFront.Builder pfb3 = new ParetoFront.Builder();
        c = PackedCriteria.withDepMins(c, -240);

        pfb3.add(c);

        assertAll(
                () -> assertTrue(pfb.fullyDominates(pfb2, -240)),
                () -> assertThrows(IllegalArgumentException.class, () -> pfb2.fullyDominates(pfb, -240)),
                () -> assertFalse(pfb3.fullyDominates(pfb, -240))
        );
    }

    @Test
    void ParetoFrontBuilderOneFullyDominates() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(-239, 2780), rand.nextInt(1, 128), rand.nextInt());
            c = PackedCriteria.withDepMins(c, rand.nextInt(-239, 2780));

            pfb.add(c);
        }

        ParetoFront.Builder pfb2 = new ParetoFront.Builder();
        long c = PackedCriteria.pack(-240, 0, 1337);

        pfb2.add(c);

        ParetoFront.Builder pfb3 = new ParetoFront.Builder();
        c = PackedCriteria.withDepMins(c, 2799);

        pfb3.add(c);

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> pfb2.fullyDominates(pfb, 42)),
                () -> assertFalse(pfb.fullyDominates(pfb2, 42)),
                () -> assertTrue(pfb3.fullyDominates(pfb, 42))
        );
    }

    @RepeatedTest(ITERATIONS)
    void ParetoFrontBuilderFullyDominatesEqual() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(-240, 2780), rand.nextInt(0, 128), rand.nextInt());
            c = PackedCriteria.withDepMins(c, 2779);

            pfb.add(c);
        }

        ParetoFront.Builder pfb2 = new ParetoFront.Builder(pfb);

        assertAll(
                () -> assertTrue(pfb.fullyDominates(pfb2, 2779)),
                () -> assertTrue(pfb2.fullyDominates(pfb, 2779))
        );
    }

    @Test
    void ParetoFrontBuilderDominatesItself() {
        ParetoFront.Builder pfb = new ParetoFront.Builder().add(PackedCriteria.withDepMins(PackedCriteria.pack(69, 69, 69), 69));

        assertTrue(pfb.fullyDominates(pfb, 69));
    }

    @Test
    void ParetoFrontBuilderAddAllDomination() {
        ParetoFront.Builder pfb = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 10; i++) {
            long c = PackedCriteria.pack(rand.nextInt(-240, 0), rand.nextInt(0, 64), rand.nextInt());
            c = PackedCriteria.withDepMins(c, rand.nextInt(0, 2780));

            pfb.add(c);
        }

        ParetoFront.Builder pfb2 = new ParetoFront.Builder();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(1, 2780), rand.nextInt(65, 127), rand.nextInt());
            c = PackedCriteria.withDepMins(c, rand.nextInt(-240, -1));

            pfb2.add(c);
        }

        ParetoFront.Builder expected = new ParetoFront.Builder(pfb);
        ParetoFront.Builder temp = new ParetoFront.Builder(pfb);

        assertAll(
                () -> assertEquals(toString(expected.build()), toString(pfb.addAll(pfb2).build())),
                () -> assertEquals(toString(expected.build()), toString(pfb2.addAll(temp).build())) // this fails
        );
    }

    @RepeatedTest(ITERATIONS)
    void ParetoFrontBuilderAddAllWorks() {
        ParetoFront.Builder expected = new ParetoFront.Builder();
        ParetoFront.Builder pfb1 = new ParetoFront.Builder();
        ParetoFront.Builder pfb2 = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 10; i++) {
            long c = PackedCriteria.pack(rand.nextInt(1, 2780), rand.nextInt(65, 127), rand.nextInt());
            c = PackedCriteria.withDepMins(c, rand.nextInt(-240, -1));
            expected.add(c);

            if (i % 2 == 0) {
                pfb1.add(c);
            }
            else {
                pfb2.add(c);
            }
        }
        assertEquals(toString(expected.build()), toString(pfb1.addAll(pfb2).build())); // should end up with the same front regardless of order added?
    }

    @RepeatedTest(ITERATIONS)
    void ParetoFrontBuilderAddAllWorksWithoutDepMins() {
        ParetoFront.Builder expected = new ParetoFront.Builder();
        ParetoFront.Builder pfb1 = new ParetoFront.Builder();
        ParetoFront.Builder pfb2 = new ParetoFront.Builder();

        Random rand = new Random();

        for (int i = 0; i < 100; i++) {
            long c = PackedCriteria.pack(rand.nextInt(1, 2780), rand.nextInt(65, 127), rand.nextInt());
            expected.add(c);

            if (i % 2 == 0) {
                pfb1.add(c);
            }
            else {
                pfb2.add(c);
            }
        }

        assertEquals(toString(expected.build()), toString(pfb1.addAll(pfb2).build()));
    }
}
