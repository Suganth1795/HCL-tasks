package com.hcl.fees;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hcl.fees.FeeCalculator.MemberTier;
import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("Day 40: FeeCalculator JUnit 5 Test Suite")
class FeeCalculatorTest {

    private FeeCalculator calculator;

    @BeforeAll
    static void initSuite() {
        System.out.println("Starting FeeCalculator JUnit 5 test suite...");
    }

    @BeforeEach
    void setUp() {
        calculator = new FeeCalculator();
    }

    @AfterEach
    void tearDown() {
        calculator = null;
    }

    @ParameterizedTest(name = "[{index}] overdueDays={0}, tier={1} -> expectedFee={2}")
    @DisplayName("Calculates slab fees accurately across normal, boundary, cap, and tier cases (10 cases)")
    @CsvSource({
            "0,  STANDARD, 0.00",
            "1,  STANDARD, 1.00",
            "5,  STANDARD, 5.00",
            "6,  STANDARD, 7.00",
            "15, STANDARD, 25.00",
            "16, STANDARD, 30.00",
            "30, STANDARD, 100.00",
            "50, STANDARD, 100.00",
            "15, PREMIUM,  12.50",
            "50, PREMIUM,  50.00"
    })
    void calculateFeeCoversNormalBoundariesAndTiers(int days, MemberTier tier, String expected) {
        // Arrange
        BigDecimal expectedFee = new BigDecimal(expected);

        // Act
        BigDecimal actualFee = calculator.calculateFee(days, tier);

        // Assert
        assertEquals(expectedFee, actualFee);
    }

    @Test
    @DisplayName("Throws IllegalArgumentException for negative days and null tier")
    void throwsOnInvalidInputs() {
        assertAll(
                () -> {
                    IllegalArgumentException ex = assertThrows(
                            IllegalArgumentException.class,
                            () -> calculator.calculateFee(-1, MemberTier.STANDARD)
                    );
                    assertEquals("overdueDays must not be negative: -1", ex.getMessage());
                },
                () -> {
                    IllegalArgumentException ex = assertThrows(
                            IllegalArgumentException.class,
                            () -> calculator.calculateFee(3, null)
                    );
                    assertEquals("tier must not be null", ex.getMessage());
                }
        );
    }

    @ParameterizedTest(name = "Boundary invalid days={0} throws IllegalArgumentException")
    @MethodSource("invalidOverdueDaysProvider")
    @DisplayName("Rejects all negative overdue day values via @MethodSource")
    void rejectsNegativeDays(int invalidDays) {
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateFee(invalidDays, MemberTier.STANDARD)
        );
    }

    static Stream<Arguments> invalidOverdueDaysProvider() {
        return Stream.of(
                Arguments.of(-1),
                Arguments.of(-10),
                Arguments.of(Integer.MIN_VALUE)
        );
    }
}
