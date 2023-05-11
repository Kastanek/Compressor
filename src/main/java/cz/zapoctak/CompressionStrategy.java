package cz.zapoctak;


import java.io.File;

/**
 * An abstract class that all Encoding/Decoding classes have to implement
 */
interface CompressionStrategy {

    /**
     * The main method for executing compression/decompression algorithms
     *
     * @throws AlgorithmExecutionException Thrown whenever any error occurs
     */
    void execute(File inputFile, File outputFile) throws AlgorithmExecutionException;

}
