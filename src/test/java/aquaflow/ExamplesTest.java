package aquaflow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Runs the bundled example programs end to end. */
class ExamplesTest {

    @ParameterizedTest
    @ValueSource(strings = {"basic-river.aqua", "river-network.aqua", "flow-analysis.aqua"})
    void exampleRunsWithoutErrors(String file) throws IOException {
        String source = Files.readString(Path.of("examples", file));

        TestSupport.Result result = TestSupport.run(source);

        assertEquals("", result.err());
        assertTrue(result.out().contains("=== Simulation Complete ==="));
    }
}
