package cz.zapoctak;

import java.io.File;

public class CompressionStrategyContext {
    private CompressionStrategy strategy;

    public void setStrategy(CompressionStrategy strategy) {
        this.strategy = strategy;
    }
    public void executeStrategy(File inputFile, File outputFile) throws AlgorithmExecutionException {
        strategy.execute(inputFile, outputFile);
    }
}
