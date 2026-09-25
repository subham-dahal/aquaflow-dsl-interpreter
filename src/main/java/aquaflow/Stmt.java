package aquaflow;


import java.util.List;

abstract class Stmt {
    interface Visitor<R> {
        R visitExpressionStmt(Expression stmt);
        R visitLetStmt(Let stmt);
        R visitOutputStmt(Output stmt);
        R visitRainStmt(Rain stmt);
        R visitSimulateStmt(Simulate stmt);
    }

    static class Expression extends Stmt {
        Expression(Expr expression) {
            this.expression = expression;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitExpressionStmt(this);
        }

        final Expr expression;
    }

    static class Let extends Stmt {
        Let(Token name, Expr initializer) {
            this.name = name;
            this.initializer = initializer;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitLetStmt(this);
        }

        final Token name;
        final Expr initializer;
    }

    static class Output extends Stmt {
        Output(Expr expression) {
            this.expression = expression;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitOutputStmt(this);
        }

        final Expr expression;
    }

    static class Rain extends Stmt {
        Rain(Expr amount) {
            this.amount = amount;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitRainStmt(this);
        }

        final Expr amount;
    }

    static class Simulate extends Stmt {
        Simulate(Expr days) {
            this.days = days;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitSimulateStmt(this);
        }

        final Expr days;
    }

    abstract <R> R accept(Visitor<R> visitor);
}
