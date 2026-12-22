package it.schener.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/** The rules must not depend on any technology: only the JDK and the engine itself can be imported. */
class EngineIndependenceTest {

    @Test
    void imports_only_the_jdk_and_the_engine() throws IOException {
        try (Stream<Path> files = Files.walk(Path.of("src/main/java/it/schener/engine"))) {
            List<String> foreign = files.filter(file -> file.toString().endsWith(".java"))
                    .flatMap(EngineIndependenceTest::lines)
                    .filter(line -> line.startsWith("import "))
                    .filter(line -> !line.matches("import (static )?(java\\.|it\\.schener\\.engine\\.).*"))
                    .toList();
            assertEquals(List.of(), foreign);
        }
    }

    private static Stream<String> lines(Path file) {
        try {
            return Files.readAllLines(file).stream();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
