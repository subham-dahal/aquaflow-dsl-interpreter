package aquaflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EnvironmentTest {

    private static Token name(String lexeme) {
        return new Token(TokenType.IDENTIFIER, lexeme, null, 1);
    }

    @Test
    void definesAndReadsVariables() {
        Environment env = new Environment();
        env.define("creek", 1.5);

        assertEquals(1.5, env.get(name("creek")));
        assertTrue(env.has("creek"));
    }

    @Test
    void readsAndAssignsThroughEnclosingScope() {
        Environment outer = new Environment();
        outer.define("creek", 1.0);
        Environment inner = new Environment(outer);

        inner.assign(name("creek"), 2.0);

        assertEquals(2.0, inner.get(name("creek")));
        assertEquals(2.0, outer.get(name("creek")));
        assertFalse(inner.has("creek"));
    }

    @Test
    void undefinedVariablesThrow() {
        Environment env = new Environment();

        Environment.RuntimeError getError = assertThrows(Environment.RuntimeError.class, () -> env.get(name("x")));
        assertEquals("Undefined variable 'x'.", getError.getMessage());
        assertThrows(Environment.RuntimeError.class, () -> env.assign(name("x"), 1.0));
    }
}
