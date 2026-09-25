package aquaflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class ScannerTest {

    private static List<TokenType> types(List<Token> tokens) {
        return tokens.stream().map(t -> t.type).toList();
    }

    @Test
    void scansRiverDefinition() {
        List<Token> tokens = TestSupport.scan("let creek = root(0.5, 10);");

        assertEquals(List.of(
                TokenType.LET, TokenType.IDENTIFIER, TokenType.EQUAL, TokenType.ROOT,
                TokenType.LEFT_PAREN, TokenType.NUMBER, TokenType.COMMA, TokenType.NUMBER,
                TokenType.RIGHT_PAREN, TokenType.SEMICOLON, TokenType.EOF), types(tokens));
        assertEquals("creek", tokens.get(1).lexeme);
    }

    @Test
    void parsesIntegerAndDecimalLiteralsAsDoubles() {
        List<Token> tokens = TestSupport.scan("42 3.75");

        assertEquals(42.0, tokens.get(0).literal);
        assertEquals(3.75, tokens.get(1).literal);
    }

    @Test
    void trailingDotIsNotPartOfNumber() {
        TestSupport.Result result = TestSupport.capture(() -> {
            List<Token> tokens = TestSupport.scan("7.");
            assertEquals(7.0, tokens.get(0).literal);
        });

        assertTrue(result.err().contains("Unexpected character."));
    }

    @Test
    void recognisesAllKeywords() {
        List<Token> tokens = TestSupport.scan("let root output rain simulate days");

        assertEquals(List.of(
                TokenType.LET, TokenType.ROOT, TokenType.OUTPUT, TokenType.RAIN,
                TokenType.SIMULATE, TokenType.DAYS, TokenType.EOF), types(tokens));
    }

    @Test
    void identifiersMayContainKeywordsDigitsAndUnderscores() {
        List<Token> tokens = TestSupport.scan("rainfall river_2 _tmp");

        assertEquals(List.of(TokenType.IDENTIFIER, TokenType.IDENTIFIER, TokenType.IDENTIFIER, TokenType.EOF),
                types(tokens));
    }

    @Test
    void skipsCommentsAndTracksLineNumbers() {
        List<Token> tokens = TestSupport.scan("// a comment\nrain 5;\n\nsimulate 1; // trailing");

        assertEquals(List.of(
                TokenType.RAIN, TokenType.NUMBER, TokenType.SEMICOLON,
                TokenType.SIMULATE, TokenType.NUMBER, TokenType.SEMICOLON, TokenType.EOF), types(tokens));
        assertEquals(2, tokens.get(0).line);
        assertEquals(4, tokens.get(3).line);
    }

    @Test
    void reportsUnexpectedCharacterAndKeepsScanning() {
        TestSupport.Result result = TestSupport.capture(() -> {
            List<Token> tokens = TestSupport.scan("rain # 5;");
            assertEquals(List.of(TokenType.RAIN, TokenType.NUMBER, TokenType.SEMICOLON, TokenType.EOF),
                    types(tokens));
        });

        assertEquals("[line 1] Error: Unexpected character.\n", result.err());
    }

    @Test
    void emptySourceProducesOnlyEof() {
        assertEquals(List.of(TokenType.EOF), types(TestSupport.scan("")));
    }
}
