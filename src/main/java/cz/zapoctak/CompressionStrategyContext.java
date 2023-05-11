package cz.zapoctak;

import java.io.File;

/**
 * Strategy context class
 */
public class CompressionStrategyContext {
    private CompressionStrategy strategy;

    /**
     * Sets passed strategy
     *
     * @param strategy strategy
     */
    public void setStrategy(CompressionStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * Executes strategy execute method -> that is compression or decompression of a file
     *
     * @param inputFile  input file for compression/decompression
     * @param outputFile output file for compression/decompression
     * @throws AlgorithmExecutionException thrown when compression/decompression fails
     */
    public void executeStrategy(File inputFile, File outputFile) throws AlgorithmExecutionException {
        strategy.execute(inputFile, outputFile);
    }
}
