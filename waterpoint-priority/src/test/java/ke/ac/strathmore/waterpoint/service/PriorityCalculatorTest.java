package ke.ac.strathmore.waterpoint.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class PriorityCalculatorTest {

    private final PriorityCalculator calculator =
            new PriorityCalculator(0.35, 0.30, 0.20, 0.15, 5000);

    @Test
    void brokenPointARanksAboveAtRiskPointB() {
        double pointA = calculator.score(true, 0.0, 50, 200, 2.5);
        double pointB = calculator.score(false, 0.80, 2000, 0, 2.5);

        assertEquals(0.838, pointA, 0.001);
        assertEquals(0.698, pointB, 0.001);
        assertTrue(pointA > pointB);
    }


    @Test
    void downtimeIsCappedAt90Days() {
        assertEquals(0.5, calculator.downtimePart(45), 0.0001);
        assertEquals(1.0, calculator.downtimePart(90), 0.0001);
        assertEquals(1.0, calculator.downtimePart(200), 0.0001);
    }
    @Test
    void accessIsCappedAt2Km() {
        assertEquals(0.5, calculator.accessPart(1.0), 0.0001);
        assertEquals(1.0, calculator.accessPart(2.0), 0.0001);
        assertEquals(1.0, calculator.accessPart(3.5), 0.0001);
        assertEquals(1.0, calculator.accessPart(null), 0.0001);
    }

    @Test
    void unknownPopulationScoresZero() {
        assertEquals(0.0, calculator.populationPart(null), 0.0001);
    }

    @Test
    void weightsThatDoNotAddUpToOneAreRejected() {
        try {
            new PriorityCalculator(0.50, 0.30, 0.20, 0.15, 5000);
            fail("Expected an error because the weights add up to 1.15");
        } catch (IllegalArgumentException e) {
            // this is what we want, so the test passes
        }
    }
}