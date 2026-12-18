package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Specification-based boundary tests for ticket pricing. */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг")
    void weekendCostsMore() {
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    @ParameterizedTest(name = "age {0} => {1}")
    @CsvSource({"0,0", "1,0", "4,0", "5,0", "6,5000", "7,5000",
        "16,5000", "17,5000", "18,10000", "19,10000", "63,10000",
        "64,10000", "65,4000", "66,4000", "119,4000", "120,4000"})
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age));
    }

    @ParameterizedTest
    @CsvSource({"-1", "121"})
    void basePriceRejectsInvalidAges(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    @ParameterizedTest
    @CsvSource({"1,10000", "2,10000", "9,10000", "10,8500", "11,8500"})
    void groupDiscountAtBoundaries(int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(30, false, groupSize));
    }

    @Test
    void weekendAddsExactlyTwentyPercent() {
        assertEquals(12000, tp.finalPrice(30, true, 1));
    }

    @Test
    void weekendSurchargePrecedesGroupDiscount() {
        assertEquals(10200, tp.finalPrice(30, true, 10));
    }

    @Test
    void finalPriceRejectsAgeAboveMaximum() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(121, false, 1));
    }
}
