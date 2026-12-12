import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.fail;

public class LocatorLinterTest {

    @Test
    void allLocatorsMustBeStable() throws Exception {
        List<String> violations = new ArrayList<>();

        checkFolder(Path.of("src/main/java/Pages"), violations);

        checkFolder(Path.of("src/main/java/Components"), violations);

        if (!violations.isEmpty()) {
            fail("Unstable locators found:\n" + String.join("\n", violations));
        }
    }

    private void checkFolder(Path folder, List<String> violations
    ) throws Exception {
        if (!Files.exists(folder)) {
            return;
        }

        try (var files = Files.walk(folder)) {
            files.filter(file -> file.toString().endsWith(".java")).forEach(file -> checkFile(file, violations));
        }
    }

    private void checkFile(
            Path file, List<String> violations
    ) {
        try {
            List<String> lines = Files.readAllLines(file);

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                int lineNumber = i + 1;

                if (line.contains("// locator-ok:")) {
                    continue;
                }

                if (line.contains("By.xpath(\"/")) {
                    addViolation(violations, file, lineNumber, "absolute XPath");
                }

                if (line.contains(":r")) {
                    addViolation(violations, file, lineNumber, "generated React ID");
                }

                if (line.matches(".*css-[A-Za-z0-9_-]+.*")) {
                    addViolation(violations, file, lineNumber, "generated CSS class");
                }

                if (line.matches(".*\\[[0-9]+].*")) {
                    addViolation(violations, file, lineNumber, "numeric index");
                }
            }
        } catch (Exception exception) {
            violations.add(file + ": cannot read file");
        }
    }

    private void addViolation(
            List<String> violations,
            Path file,
            int lineNumber,
            String problem
    ) {
        violations.add(
                file
                        + ":"
                        + lineNumber
                        + " - "
                        + problem
        );
    }
}