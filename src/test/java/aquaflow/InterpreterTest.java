package aquaflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InterpreterTest {

    @Test
    void outputsRiverDefinition() {
        TestSupport.Result result = TestSupport.run("let creek = root(50, 10); output creek;");

        assertEquals("Output: River(flow=50.00 m3/s, rainTrigger=10.0 mm)\n", result.out());
        assertEquals("", result.err());
    }

    @Test
    void addingRiversSumsTheirFlows() {
        TestSupport.Result result = TestSupport.run("""
                let a = root(50, 10);
                let b = root(25, 5);
                let total = a + b;
                output total;
                """);

        assertEquals("Output: 75.0\n", result.out());
    }

    @Test
    void groupedCombinationEvaluatesInnerExpression() {
        TestSupport.Result result = TestSupport.run("let a = root(1, 0); output (a + 2) + 3;");

        assertEquals("Output: 6.0\n", result.out());
    }

    @Test
    void rainStatementRecordsRainfall() {
        TestSupport.Result result = TestSupport.run("rain 12.5;");

        assertEquals("Rainfall: 12.5 mm\n", result.out());
    }

    @Test
    void simulationAddsRunoffOnlyWhenRainExceedsTrigger() {
        // (91.4 - 5.0) mm over 1 km² spread across a day = 86.4 * 1000 / 86400 = 1.0 m³/s
        TestSupport.Result result = TestSupport.run("""
                let creek = root(1.0, 5.0);
                rain 91.4;
                rain 4.0;
                simulate 2;
                """);

        String out = result.out();
        assertTrue(out.contains("=== Water Flow Simulation (2 days) ==="));
        assertTrue(out.contains("Day 1:\n  Rainfall: 91.4 mm\n  creek: 2.00 m3/s"));
        // Below the trigger no extra runoff is added to the carried-over flow.
        assertTrue(out.contains("Day 2:\n  Rainfall: 4.0 mm\n  creek: 2.00 m3/s"));
        assertTrue(out.contains("=== Simulation Complete ==="));
    }

    @Test
    void daysWithoutRecordedRainfallAreDry() {
        TestSupport.Result result = TestSupport.run("let creek = root(3, 1); simulate 1;");

        assertTrue(result.out().contains("Rainfall: 0.0 mm\n  creek: 3.00 m3/s"));
    }

    @Test
    void simulationOnlyIncludesRiverDefinitions() {
        TestSupport.Result result = TestSupport.run("""
                let a = root(1, 0);
                let b = root(2, 0);
                let total = a + b;
                simulate 1;
                """);

        assertTrue(result.out().contains("  a: 1.00 m3/s"));
        assertTrue(result.out().contains("  b: 2.00 m3/s"));
        assertFalse(result.out().contains("total:"));
    }

    @Test
    void simulationWithoutRiversSaysSo() {
        TestSupport.Result result = TestSupport.run("simulate 2;");

        assertTrue(result.out().contains("No rivers defined for simulation."));
    }

    @Test
    void undefinedVariableIsRuntimeErrorAndStopsExecution() {
        TestSupport.Result result = TestSupport.run("output missing; rain 5;");

        assertTrue(result.err().startsWith("Undefined variable 'missing'."));
        assertFalse(result.out().contains("Rainfall"));
    }

    @Test
    void interpreterKeepsStateAcrossCalls() {
        Interpreter interpreter = new Interpreter();
        TestSupport.run("let creek = root(4, 1);", interpreter);

        TestSupport.Result result = TestSupport.run("output creek;", interpreter);

        assertEquals("Output: River(flow=4.00 m3/s, rainTrigger=1.0 mm)\n", result.out());
    }
}
