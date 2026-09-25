package aquaflow;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

/** Helpers for running AquaFlow source in tests while capturing stdout/stderr. */
final class TestSupport {

    record Result(String out, String err) {}

    private TestSupport() {
    }

    static List<Token> scan(String source) {
        return new Scanner(source).scanTokens();
    }

    static List<Stmt> parse(String source) {
        return new Parser(scan(source)).parse();
    }

    /** Scans, parses and interprets {@code source} with a fresh interpreter. */
    static Result run(String source) {
        return run(source, new Interpreter());
    }

    static Result run(String source, Interpreter interpreter) {
        return capture(() -> {
            List<Stmt> statements = parse(source);
            interpreter.interpret(statements);
        });
    }

    static Result capture(Runnable action) {
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(out, true));
            System.setErr(new PrintStream(err, true));
            action.run();
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
        return new Result(normalize(out.toString()), normalize(err.toString()));
    }

    private static String normalize(String text) {
        return text.replace("\r\n", "\n");
    }
}
