package cz.zapoctak;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collections;

class HuffmanEncodingTest {

    private HuffmanEncoding huffmanEncoding;
    private File inputFile;
    private File outputFile;

    @BeforeEach
    void setUp() throws IOException {
        huffmanEncoding = new HuffmanEncoding();
        inputFile = File.createTempFile("testInput", ".txt");
        outputFile = File.createTempFile("testOutput", ".txt");
        Files.write(inputFile.toPath(), Collections.singletonList("Hello World!"));
    }

    @Test
    void testExecuteWithValidFiles() {
        Assertions.assertDoesNotThrow(() -> huffmanEncoding.execute(inputFile, outputFile));
    }

    @Test
    void testExecuteWithInvalidFile() {
        File invalidFile = new File("non/existing/file");
        Assertions.assertThrows(AlgorithmExecutionException.class, () -> huffmanEncoding.execute(invalidFile, outputFile));
    }

    // Additional test methods for getSymbolsFrequency, encode, and countByte
    // ...
    @AfterEach
    void tearDown() {
        inputFile.delete();
        outputFile.delete();
    }
}
