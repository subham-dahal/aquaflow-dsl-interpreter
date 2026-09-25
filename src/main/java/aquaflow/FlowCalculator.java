package aquaflow;

import java.util.*;

// Calculates water flow based on rainfall and river characteristics
public class FlowCalculator {
    
    // Represents a river's flow state at a given day
    public static class FlowState {
        public final double flowOut;
        public final double[] rainfallHistory; // Last 10 days of rainfall
        
        public FlowState(double flowOut, double[] rainfallHistory) {
            this.flowOut = flowOut;
            this.rainfallHistory = rainfallHistory.clone();
        }
    }
    
    // River definition with catchment characteristics
    public static class RiverDef {
        public final String name;
        public final double baseFlow;        // Base flow from upstream
        public final double rainTrigger;     // Rain threshold to start flow
        public final double catchmentArea;   // Area in km²
        public final double[] upstreamFlows; // Flows from upstream rivers
        
        public RiverDef(String name, double baseFlow, double rainTrigger, 
                       double catchmentArea, double[] upstreamFlows) {
            this.name = name;
            this.baseFlow = baseFlow;
            this.rainTrigger = rainTrigger;
            this.catchmentArea = catchmentArea;
            this.upstreamFlows = upstreamFlows.clone();
        }
    }
    
    // Calculate flow for a single day
    public static FlowState calculateFlow(RiverDef river, double[] rainfallHistory) {
        // Sum of upstream flows
        double upstreamFlow = 0.0;
        for (double flow : river.upstreamFlows) {
            upstreamFlow += flow;
        }
        
        // Calculate flow from rainfall over the last 10 days
        double rainfallFlow = 0.0;
        for (int i = 0; i < Math.min(10, rainfallHistory.length); i++) {
            double rain = rainfallHistory[i];
            if (rain > river.rainTrigger) {
                // Convert rainfall (mm) to flow (m³/s)
                // Simplified: 1mm rain over 1km² = 1000 m³
                // Assuming 1 day is 86400 seconds
                double dailyFlow = (rain - river.rainTrigger) * river.catchmentArea * 1000.0 / 86400.0;
                rainfallFlow += dailyFlow;
            }
        }
        
        double totalFlow = upstreamFlow + rainfallFlow + river.baseFlow;
        
        return new FlowState(totalFlow, rainfallHistory);
    }
    
    // Simulate multiple days
    public static List<FlowState> simulate(RiverDef river, double[] dailyRainfall, int days) {
        List<FlowState> results = new ArrayList<>();
        double[] rainfallHistory = new double[10]; // Track last 10 days
        
        for (int day = 0; day < days; day++) {
            // Shift rainfall history
            for (int i = 9; i > 0; i--) {
                rainfallHistory[i] = rainfallHistory[i-1];
            }
            // Add today's rainfall
            rainfallHistory[0] = day < dailyRainfall.length ? dailyRainfall[day] : 0.0;
            
            // Calculate flow for this day
            FlowState state = calculateFlow(river, rainfallHistory);
            results.add(state);
        }
        
        return results;
    }
    
    // Convert rainfall to flow rate
    public static double rainfallToFlow(double rainfall, double catchmentArea, double rainTrigger) {
        if (rainfall <= rainTrigger) return 0.0;
        
        // Convert mm to m³/s
        // 1mm over 1km² = 1000 m³
        // 1 day = 86400 seconds
        return (rainfall - rainTrigger) * catchmentArea * 1000.0 / 86400.0;
    }
}
