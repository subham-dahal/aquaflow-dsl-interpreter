package aquaflow;

import java.util.*;

// Interprets and executes the water flow DSL programs
public class Interpreter implements Expr.Visitor<Object>, Stmt.Visitor<Void> {
    public Environment globals = new Environment();
    private Environment environment = globals;
    private List<Double> rainfallHistory = new ArrayList<>();
    
    public Interpreter() {
        
    }
    
    // Execute a list of statements
    public void interpret(List<Stmt> statements) {
        try {
            for (Stmt statement : statements) {
                if (statement != null) {
                    execute(statement);
                }
            }
        } catch (Environment.RuntimeError error) {
            AquaFlow.runtimeError(error);
        }
    }
    
    private void execute(Stmt stmt) {
        stmt.accept(this);
    }
    
    // Statement visitors
    @Override
    public Void visitExpressionStmt(Stmt.Expression stmt) {
        evaluate(stmt.expression);
        return null;
    }
    
    @Override
    public Void visitLetStmt(Stmt.Let stmt) {
        Object value = evaluate(stmt.initializer);
        environment.define(stmt.name.lexeme, value);
        return null;
    }
    
    @Override
    public Void visitOutputStmt(Stmt.Output stmt) {
        Object value = evaluate(stmt.expression);
        
        // Format output nicely based on value type
        if (value instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> riverDef = (Map<String, Object>) value;
            double flow = (Double) riverDef.get("flow");
            double rainTrigger = (Double) riverDef.get("rainTrigger");
            System.out.println("Output: River(flow=" + String.format("%.2f", flow) + " m3/s, rainTrigger=" + String.format("%.1f", rainTrigger) + " mm)");
        } else {
            System.out.println("Output: " + value);
        }
        return null;
    }
    
    @Override
    public Void visitRainStmt(Stmt.Rain stmt) {
        Object amount = evaluate(stmt.amount);
        if (amount instanceof Double) {
            rainfallHistory.add((Double) amount);
            System.out.println("Rainfall: " + amount + " mm");
        } else {
            throw new Environment.RuntimeError(new Token(TokenType.NUMBER, "rain", amount, 0), 
                "Rain amount must be a number.");
        }
        return null;
    }
    
    @Override
    public Void visitSimulateStmt(Stmt.Simulate stmt) {
        Object days = evaluate(stmt.days);
        if (days instanceof Double) {
            int numDays = ((Double) days).intValue();
            simulateFlow(numDays);
        } else {
            throw new Environment.RuntimeError(new Token(TokenType.NUMBER, "simulate", days, 0), 
                "Simulation days must be a number.");
        }
        return null;
    }
    
    // Expression visitors
    @Override
    public Object visitBinaryExpr(Expr.Binary expr) {
        Object left = evaluate(expr.left);
        Object right = evaluate(expr.right);
        
        switch (expr.operator.type) {
            case PLUS:
                // Handle river addition - add their flow values
                double leftFlow = getFlowValue(left);
                double rightFlow = getFlowValue(right);
                return leftFlow + rightFlow;
        }
        
       
        return null;
    }
    
    // method to extract flow value from river definition 
    private double getFlowValue(Object value) {
        if (value instanceof Double) {
            return (Double) value;
        } else if (value instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> riverDef = (Map<String, Object>) value;
            return (Double) riverDef.get("flow");
        } else {
            throw new Environment.RuntimeError(new Token(TokenType.NUMBER, "binary", value, 0), 
                "Cannot add non-numeric values.");
        }
    }
    
    @Override
    public Object visitGroupingExpr(Expr.Grouping expr) {
        return evaluate(expr.expression);
    }
    
    @Override
    public Object visitRootExpr(Expr.Root expr) {
        double flow = ((Double) expr.flow.literal);
        double rainTrigger = ((Double) expr.rainTrigger.literal);
        
        // Create a river definition object
        Map<String, Object> riverDef = new HashMap<>();
        riverDef.put("flow", flow);
        riverDef.put("rainTrigger", rainTrigger);
        riverDef.put("catchmentArea", 1.0); // Default 1 km²
        riverDef.put("upstreamFlows", new double[0]);
        
        return riverDef;
    }
    
    @Override
    public Object visitVariableExpr(Expr.Variable expr) {
        return environment.get(expr.name);
    }

    @Override
    public Object visitLiteralExpr(Expr.Literal expr) {
        return expr.value;
    }
    
    private Object evaluate(Expr expr) {
        return expr.accept(this);
    }
    
    // Simulate water flow over time
    private void simulateFlow(int days) {
        System.out.println("\n=== Water Flow Simulation (" + days + " days) ===");
        
        // Get all river definitions
        Map<String, Object> rivers = new HashMap<>();
        for (Map.Entry<String, Object> entry : environment.getAllValues().entrySet()) {
            if (entry.getValue() instanceof Map) {
                rivers.put(entry.getKey(), entry.getValue());
            }
        }
        
        if (rivers.isEmpty()) {
            System.out.println("No rivers defined for simulation.");
            return;
        }
        
        // Simulate each day
        for (int day = 0; day < days; day++) {
            System.out.println("\nDay " + (day + 1) + ":");
            
            // Get today's rainfall
            double todayRain = day < rainfallHistory.size() ? rainfallHistory.get(day) : 0.0;
            System.out.println("  Rainfall: " + todayRain + " mm");
            
            // Calculate flows for each river
            for (Map.Entry<String, Object> entry : rivers.entrySet()) {
                String riverName = entry.getKey();
                @SuppressWarnings("unchecked")
                Map<String, Object> riverDef = (Map<String, Object>) entry.getValue();
                
                double baseFlow = (Double) riverDef.get("flow");
                double rainTrigger = (Double) riverDef.get("rainTrigger");
                double catchmentArea = (Double) riverDef.get("catchmentArea");
                
                // Calculate flow from rainfall
                double rainfallFlow = 0.0;
                if (todayRain > rainTrigger) {
                    rainfallFlow = FlowCalculator.rainfallToFlow(todayRain, catchmentArea, rainTrigger);
                }
                
               
                double totalFlow = baseFlow + rainfallFlow;
                
                System.out.println("  " + riverName + ": " + String.format("%.2f", totalFlow) + " m3/s");
                
                // Update river definition for next iteration
                riverDef.put("flow", totalFlow);
            }
        }
        
        System.out.println("\n=== Simulation Complete ===");
    }
}
