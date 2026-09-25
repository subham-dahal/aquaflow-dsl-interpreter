package aquaflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class ParserTest {

    private static String ast(String source) {
        return new AstPrinter().print(TestSupport.parse(source)).trim();
    }

    @Test
    void parsesRootDefinition() {
        assertEquals("(let creek (root 0.5 10.0))", ast("let creek = root(0.5, 10);"));
    }

    @Test
    void combinationIsLeftAssociative() {
        assertEquals("(let main (+ (+ a b) c))", ast("let main = a + b + c;"));
    }

    @Test
    void parenthesesCreateGrouping() {
        assertEquals("(let main (+ a (group (+ b c))))", ast("let main = a + (b + c);"));
    }

    @Test
    void parsesEveryStatementKind() {
        String source = """
                let a = root(1, 2);
                output a;
                rain 12.5;
                simulate 3;
                a + 1;
                """;

        assertEquals(String.join("\n",
                "(let a (root 1.0 2.0))",
                "(output a)",
                "(rain 12.5)",
                "(simulate 3.0)",
                "(expr-stmt (+ a 1.0))"), ast(source));
    }

    @Test
    void missingSemicolonIsReported() {
        TestSupport.Result result = TestSupport.capture(() -> TestSupport.parse("let a = root(1, 2)"));

        assertEquals("[line 1] Error at end: Expect ';' after river definition.\n", result.err());
    }

    @Test
    void rootRequiresNumericArguments() {
        TestSupport.Result result = TestSupport.capture(() -> TestSupport.parse("let a = root(x, 2);"));

        assertTrue(result.err().contains("Error at 'x': Expect flow amount."));
    }

    @Test
    void recoversAfterSyntaxErrorAndParsesFollowingStatements() {
        List<Stmt> statements = new ArrayList<>();
        TestSupport.Result result = TestSupport.capture(() ->
                statements.addAll(TestSupport.parse("let = 5;\nrain 3;\nsimulate 1;")));

        assertTrue(result.err().contains("[line 1] Error at '=': Expect river name."));
        assertEquals(3, statements.size());
        assertNull(statements.get(0));
        assertTrue(statements.get(1) instanceof Stmt.Rain);
        assertTrue(statements.get(2) instanceof Stmt.Simulate);
    }
}
