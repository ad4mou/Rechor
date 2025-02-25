package ch.epfl.rechor.journey;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MyPackedCriteriaTest {
    @Test
    void testPackValid() {
        long packed = PackedCriteria.pack(300, 5, 123456);
        assertAll(
                () -> assertEquals(300, PackedCriteria.arrMins(packed)),
                () -> assertEquals(5, PackedCriteria.changes(packed)),
                () -> assertEquals(123456, PackedCriteria.payload(packed)));
    }

    @Test
    void testPackInvalidArrivalTime() {
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.pack(-300, 5, 123));
    }

    @Test
    void testPackInvalidArrivalTime2() {
            assertThrows(IllegalArgumentException.class, () -> PackedCriteria.pack(3000, 5, 123));
    }

    @Test
    void testPackInvalidChanges() {
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.pack(300, 128, 123));
    }

    @Test
    void testHasDepMins() {
        long packedWithoutDep = PackedCriteria.pack(400, 2, 789);
        assertFalse(PackedCriteria.hasDepMins(packedWithoutDep));

        long packedWithDep = PackedCriteria.withDepMins(packedWithoutDep, 200);
        assertTrue(PackedCriteria.hasDepMins(packedWithDep));
    }

    @Test
    void testDepMins() {
        long packed = PackedCriteria.pack(400, 3, 999);
        long withDep = PackedCriteria.withDepMins(packed, 200);
        assertEquals(200, PackedCriteria.depMins(withDep));
    }

    @Test
    void testDepMinsThrowsException() {
        long packed = PackedCriteria.pack(400, 3, 999);
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.depMins(packed));
    }

    @Test
    void testWithoutDepMins() {
        long packed = PackedCriteria.pack(500, 1, 888);
        long withDep = PackedCriteria.withDepMins(packed, 150);
        long withoutDep = PackedCriteria.withoutDepMins(withDep);
        assertFalse(PackedCriteria.hasDepMins(withoutDep));
    }

    @Test
    void testWithAdditionalChange() {
        long packed = PackedCriteria.pack(600, 3, 777);
        long modified = PackedCriteria.withAdditionalChange(packed);
        assertEquals(4, PackedCriteria.changes(modified));
    }

    @Test
    void testWithPayload() {
        long packed = PackedCriteria.pack(700, 4, 555);
        long modified = PackedCriteria.withPayload(packed, 999);
        assertEquals(999, PackedCriteria.payload(modified));
    }

    @Test
    void testDominatesOrIsEqual() {
        long criteria1 = PackedCriteria.pack(800, 3, 333);
        long criteria2 = PackedCriteria.pack(800, 3, 333);
        assertTrue(PackedCriteria.dominatesOrIsEqual(criteria1, criteria2));
    }

    @Test
    void testDominatesOrIsEqual2() {
        long criteria1 = PackedCriteria.pack(801, 1, 333);
        long criteria2 = PackedCriteria.pack(800, 3, 333);
        assertFalse(PackedCriteria.dominatesOrIsEqual(criteria1, criteria2));
    }

    @Test
    void testDominatesOrIsEqualWithDepMismatch() {
        long criteria1 = PackedCriteria.withDepMins(PackedCriteria.pack(900, 2, 111), 100);
        long criteria2 = PackedCriteria.pack(900, 2, 111);
        assertThrows(IllegalArgumentException.class, () -> PackedCriteria.dominatesOrIsEqual(criteria1, criteria2));
    }

}