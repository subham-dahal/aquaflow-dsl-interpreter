package aquaflow;

import java.util.ArrayList;
import java.util.List;

public class Parser {
    private static class ParseError extends RuntimeException {}

    private final List<Token> tokens;
    private int current = 0;

    Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    List<Stmt> parse() {
        List<Stmt> statements = new ArrayList<>();
        while (!isAtEnd()) {
            statements.add(declaration());
        }
        return statements;
    }

    private Stmt declaration() {
        try {
            if (match(TokenType.LET)) return letDeclaration();
            if (match(TokenType.OUTPUT)) return outputStatement();
            if (match(TokenType.RAIN)) return rainStatement();
            if (match(TokenType.SIMULATE)) return simulateStatement();
            return expressionStatement();
        } catch (ParseError error) {
            synchronize();
            return null;
        }
    }

    private Stmt letDeclaration() {
        Token name = consume(TokenType.IDENTIFIER, "Expect river name.");
        consume(TokenType.EQUAL, "Expect '=' after river name.");
        Expr initializer = expression();
        consume(TokenType.SEMICOLON, "Expect ';' after river definition.");
        return new Stmt.Let(name, initializer);
    }
    
    private Stmt outputStatement() {
        Expr value = expression();
        consume(TokenType.SEMICOLON, "Expect ';' after output value.");
        return new Stmt.Output(value);
    }

    private Stmt rainStatement() {
        Expr amount = primary();
        consume(TokenType.SEMICOLON, "Expect ';' after rain amount.");
        return new Stmt.Rain(amount);
    }

    private Stmt simulateStatement() {
        Expr days = primary();
        consume(TokenType.SEMICOLON, "Expect ';' after simulation days.");
        return new Stmt.Simulate(days);
    }

    private Stmt expressionStatement() {
        Expr expr = expression();
        consume(TokenType.SEMICOLON, "Expect ';' after expression.");
        return new Stmt.Expression(expr);
    }

    private Expr expression() {
        return combination();
    }

    private Expr combination() {
        Expr expr = term();
        while (match(TokenType.PLUS)) {
            Token operator = previous();
            Expr right = term();
            expr = new Expr.Binary(expr, operator, right);
        }
        return expr;
    }

    private Expr term() {
        return primary();
    }

    private Expr primary() {
        if (match(TokenType.NUMBER)) {
            return new Expr.Literal(previous().literal);
        }

        if (match(TokenType.IDENTIFIER)) {
            return new Expr.Variable(previous());
        }

        if (match(TokenType.ROOT)) {
            consume(TokenType.LEFT_PAREN, "Expect '(' after 'root'.");
            Token flow = consume(TokenType.NUMBER, "Expect flow amount.");
            consume(TokenType.COMMA, "Expect ',' separating arguments.");
            Token rain = consume(TokenType.NUMBER, "Expect rain trigger amount.");
            consume(TokenType.RIGHT_PAREN, "Expect ')' after arguments.");
            return new Expr.Root(flow, rain);
        }

        if (match(TokenType.LEFT_PAREN)) {
            Expr expr = expression();
            consume(TokenType.RIGHT_PAREN, "Expect ')' after expression.");
            return new Expr.Grouping(expr);
        }

        throw error(peek(), "Expect expression.");
    }

    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) {
                advance();
                return true;
            }
        }
        return false;
    }

    private Token consume(TokenType type, String message) {
        if (check(type)) return advance();
        throw error(peek(), message);
    }

    private boolean check(TokenType type) {
        if (isAtEnd()) return false;
        return peek().type == type;
    }

    private Token advance() {
        if (!isAtEnd()) current++;
        return previous();
    }

    private boolean isAtEnd() {
        return peek().type == TokenType.EOF;
    }

    private Token peek() {
        return tokens.get(current);
    }

    private Token previous() {
        return tokens.get(current - 1);
    }

    private ParseError error(Token token, String message) {
        AquaFlow.error(token, message);
        return new ParseError();
    }

    private void synchronize() {
        advance();
        while (!isAtEnd()) {
            if (previous().type == TokenType.SEMICOLON) return;
            switch (peek().type) {
                case LET:
                case OUTPUT:
                case RAIN:
                case SIMULATE:
                    return;
            }
            advance();
        }
    }
}
