package aquaflow;

import java.util.*;

// Environment to store variables and their values during execution
public class Environment {
    private final Map<String, Object> values = new HashMap<>();
    private final Environment enclosing;
    
    public Environment() {
        this.enclosing = null;
    }
    
    public Environment(Environment enclosing) {
        this.enclosing = enclosing;
    }
    
    // Define a variable
    public void define(String name, Object value) {
        values.put(name, value);
    }
    
    // Get a variable's value
    public Object get(Token name) {
        if (values.containsKey(name.lexeme)) {
            return values.get(name.lexeme);
        }
        
        if (enclosing != null) return enclosing.get(name);
        
        throw new RuntimeError(name, "Undefined variable '" + name.lexeme + "'.");
    }
    
    // Assign to a variable
    public void assign(Token name, Object value) {
        if (values.containsKey(name.lexeme)) {
            values.put(name.lexeme, value);
            return;
        }
        
        if (enclosing != null) {
            enclosing.assign(name, value);
            return;
        }
        
        throw new RuntimeError(name, "Undefined variable '" + name.lexeme + "'.");
    }
    
    // Get all defined variables
    public Map<String, Object> getAllValues() {
        return new HashMap<>(values);
    }
    
    // Check if variable exists
    public boolean has(String name) {
        return values.containsKey(name);
    }
    
    // Runtime error class
    public static class RuntimeError extends RuntimeException {
        final Token token;
        
        RuntimeError(Token token, String message) {
            super(message);
            this.token = token;
        }
    }
}
