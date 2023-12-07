package cz.zapoctak;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collections;
import java.util.List;

public class RunLengthEncodingTest {

    private RunLengthEncoding runLengthEncoding;
    private File inputFile;
    private File outputFile;

    @BeforeEach
    void setUp() throws IOException {
        runLengthEncoding = new RunLengthEncoding();
        // Create temporary files for testing
        inputFile = File.createTempFile("testInput", ".txt");
        outputFile = File.createTempFile("testOutput", ".txt");

        Files.write(inputFile.toPath(), Collections.singletonList("AAABBCDDDD"));

    }

    @Test
    void testEncodeWritesCorrectContent() throws AlgorithmExecutionException, IOException {
        runLengthEncoding.execute(inputFile, outputFile);

        // Read the contents of the output file
        String outputContent = new String(Files.readAllBytes(outputFile.toPath())).trim();

        // Expected output for "AAABBCDDDD" with Run-length encoding
        String expectedOutput = "A3B2C1D4"; // Adjust this based on your actual encoding output
        Assertions.assertEquals(expectedOutput, outputContent);
    }

    @AfterEach
    void tearDown() {
        inputFile.delete();
        outputFile.delete();
    }
}
