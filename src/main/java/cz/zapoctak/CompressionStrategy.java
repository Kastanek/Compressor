package cz.zapoctak;


import java.io.File;

/**
 * An interface that all Encoding/Decoding classes have to implement
 */
interface CompressionStrategy {

    /**
     * Method for executing compression/decompression algorithms
     *
     * @throws AlgorithmExecutionException Thrown whenever any error occurs
     */
    void execute(File inputFile, File outputFile) throws AlgorithmExecutionException;

}
