package aquaflow;

import java.util.List;

// A helper class to print the AST in a readable format.
public class AstPrinter implements Expr.Visitor<String>, Stmt.Visitor<String> {

    String print(List<Stmt> statements) {
        StringBuilder builder = new StringBuilder();
        for (Stmt statement : statements) {
            builder.append(statement.accept(this)).append("\n");
        }
        return builder.toString();
    }

    @Override
    public String visitExpressionStmt(Stmt.Expression stmt) {
        return parenthesize("expr-stmt", stmt.expression);
    }

    @Override
    public String visitLetStmt(Stmt.Let stmt) {
        return parenthesize("let " + stmt.name.lexeme, stmt.initializer);
    }

    @Override
    public String visitOutputStmt(Stmt.Output stmt) {
        return parenthesize("output", stmt.expression);
    }

    @Override
    public String visitRainStmt(Stmt.Rain stmt) {
        return parenthesize("rain", stmt.amount);
    }

    @Override
    public String visitSimulateStmt(Stmt.Simulate stmt) {
        return parenthesize("simulate", stmt.days);
    }

    @Override
    public String visitBinaryExpr(Expr.Binary expr) {
        return parenthesize(expr.operator.lexeme, expr.left, expr.right);
    }

    @Override
    public String visitGroupingExpr(Expr.Grouping expr) {
        return parenthesize("group", expr.expression);
    }

    @Override
    public String visitRootExpr(Expr.Root expr) {
        return "(root " + expr.flow.literal + " " + expr.rainTrigger.literal + ")";
    }

    @Override
    public String visitVariableExpr(Expr.Variable expr) {
        return expr.name.lexeme;
    }

    @Override
    public String visitLiteralExpr(Expr.Literal expr) {
        if (expr.value == null) return "nil";
        return expr.value.toString();
    }

    private String parenthesize(String name, Expr... exprs) {
        StringBuilder builder = new StringBuilder();
        builder.append("(").append(name);
        for (Expr expr : exprs) {
            builder.append(" ");
            builder.append(expr.accept(this));
        }
        builder.append(")");
        return builder.toString();
    }
}
