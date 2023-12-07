package cz.zapoctak;

import org.junit.jupiter.api.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class ParserTest {


    private Parser parser;
    private CompressionStrategy mockStrategy;
    private File tempInputFile;
    private File tempOutputFile;

    @BeforeEach
    void setUp() throws IOException {
        parser = new Parser();
        mockStrategy = mock(CompressionStrategy.class);
        parser.addStrategyOption(mockStrategy, 'c', "Compress", "<input file> <output file>");
        parser.addTag('v', "Verbose", "");
        parser.addTag('h', "Help", "");

        // Create temporary files for testing
        tempInputFile = Files.createTempFile("testInput", ".txt").toFile();
        tempOutputFile = Files.createTempFile("testOutput", ".txt").toFile();
        Files.write(tempInputFile.toPath(), Collections.singletonList("AAABBCDDDD"));
    }

    @Test
    void testValidArgumentParsing() throws ParsingException {
        String[] args = {"-c", tempInputFile.getAbsolutePath(), tempOutputFile.getAbsolutePath()};
        parser.parse(args);
        assertEquals(tempInputFile, parser.getInputFile());
        assertEquals(tempOutputFile, parser.getOutputFile());
        assertEquals(mockStrategy, parser.getStrategy());
    }

    @Test
    void testInvalidArgumentHandling() {
        String[] args = {"-x"};
        assertThrows(ParsingException.class, () -> parser.parse(args));
    }

    @Test
    void testFileExistenceCheck() {
        String[] args = {"-c", "nonexistentfile.txt", "output.txt"};
        assertThrows(ParsingException.class, () -> parser.parse(args));
    }

    // Additional test methods for other scenarios
    // ...

    @AfterEach
    void tearDown() {
        tempInputFile.delete();
        tempOutputFile.delete();
    }
}


