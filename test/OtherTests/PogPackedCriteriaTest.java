package OtherTests;

import ch.epfl.rechor.journey.PackedCriteria;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PogPackedCriteriaTest {

    // Example 2.2.6
    @Test
    void PackedCriteriaPacksNonTrivialInputWithoutDepTime() {
        int arrMins = 9 * 60;
        int changes = 2;
        int payload = 71984192;

        long expected = 0b0_000000000000_001100001100_0000010_00000100010010100110010001000000L;
        long actual = PackedCriteria.pack(arrMins, changes, payload);

        assertEquals(expected, actual);
    }

    // 2.2.3
    @Test
    void PackedCriteriaPacksNonTrivialInputWithDepTime() {
        int arrMins = 12 * 60 + 34;
        int depMins = 12 * 60 + 34;
        int changes = 80;
        int payload = 17832941;

        long expected = 0b0_110000011101_001111100010_1010000_00000001000100000001101111101101L;
        long actual = PackedCriteria.withDepMins(PackedCriteria.pack(arrMins, changes, payload), depMins);

        assertEquals(expected, actual);
    }

    // Example 2.2.6
    @Test
    void PackedCriteriaArrMinsNonTrivialInput() {
        int arrMins = 9 * 60;
        int changes = 2;
        int payload = 71984192;

        long crit = PackedCriteria.pack(arrMins, changes, payload);

        assertEquals(arrMins, PackedCriteria.arrMins(crit));
    }

    // 2.2.3
    @Test
    void PackedCriteriaDepMinsNonTrivialInput() {
        int arrMins = 12 * 60 + 34;
        int depMins = 12 * 60 + 34;
        int changes = 80;
        int payload = 17832941;

        long crit = PackedCriteria.withDepMins(PackedCriteria.pack(arrMins, changes, payload), depMins);

        assertEquals(depMins, PackedCriteria.depMins(crit));
    }

    @Test
    void PackedCriteriaChangesNonTrivialInput() {
        int arrMins = 14 * 60 + 24;
        int depMins = 5 * 60 + 6;
        int changes = 69;
        int payload = 1787138491;

        long crit = PackedCriteria.withDepMins(PackedCriteria.pack(arrMins, changes, payload), depMins);

        assertEquals(changes, PackedCriteria.changes(crit));
    }

    // 2.2.2
    @Test
    void PackedCriteriaDominatesStrictlyDominatingInputs() {
        long crit1 = PackedCriteria.withDepMins(PackedCriteria.pack(9 * 60, 1, 126349), 8 * 60 + 5);
        long crit2 = PackedCriteria.withDepMins(PackedCriteria.pack(9 * 60, 2, 198729), 8 * 60);

        assertTrue(PackedCriteria.dominatesOrIsEqual(crit1, crit2));
    }
}
