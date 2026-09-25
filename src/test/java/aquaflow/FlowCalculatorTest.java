package aquaflow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

class FlowCalculatorTest {

    private static final double DELTA = 1e-9;

    @Test
    void noRunoffAtOrBelowTrigger() {
        assertEquals(0.0, FlowCalculator.rainfallToFlow(5.0, 1.0, 5.0), DELTA);
        assertEquals(0.0, FlowCalculator.rainfallToFlow(2.0, 1.0, 5.0), DELTA);
    }

    @Test
    void runoffScalesWithExcessRainAndCatchmentArea() {
        // 86.4 mm excess over 1 km² in one day = 1 m³/s
        assertEquals(1.0, FlowCalculator.rainfallToFlow(91.4, 1.0, 5.0), DELTA);
        assertEquals(2.5, FlowCalculator.rainfallToFlow(91.4, 2.5, 5.0), DELTA);
    }

    @Test
    void calculateFlowCombinesBaseUpstreamAndRainfall() {
        FlowCalculator.RiverDef river = new FlowCalculator.RiverDef("r", 0.5, 0.0, 1.0, new double[] {1.0, 2.0});

        FlowCalculator.FlowState state = FlowCalculator.calculateFlow(river, new double[] {86.4, 86.4});

        assertEquals(0.5 + 3.0 + 2.0, state.flowOut, DELTA);
    }

    @Test
    void simulateUsesRollingTenDayRainfallWindow() {
        FlowCalculator.RiverDef river = new FlowCalculator.RiverDef("r", 0.0, 0.0, 1.0, new double[0]);
        double[] rainfall = {86.4};

        List<FlowCalculator.FlowState> states = FlowCalculator.simulate(river, rainfall, 11);

        assertEquals(11, states.size());
        // The day-1 storm contributes for ten days, then drops out of the window.
        assertEquals(1.0, states.get(0).flowOut, DELTA);
        assertEquals(1.0, states.get(9).flowOut, DELTA);
        assertEquals(0.0, states.get(10).flowOut, DELTA);
    }

    @Test
    void riverDefCopiesUpstreamFlows() {
        double[] upstream = {1.0};
        FlowCalculator.RiverDef river = new FlowCalculator.RiverDef("r", 0.0, 0.0, 1.0, upstream);

        upstream[0] = 99.0;

        assertEquals(1.0, river.upstreamFlows[0], DELTA);
    }
}
