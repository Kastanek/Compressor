package cz.zapoctak;


import java.io.File;

/**
 * An abstract class that all Encoding/Decoding classes have to implement
 */
public abstract class CompressionStrategy {

    /**
     * The main method for executing compression/decompression algorithms
     * @throws AlgorithmExecutionException Thrown whenever any error occurs
     */
    abstract void execute(File inputFile, File outputFile) throws AlgorithmExecutionException;

    /**
     * Setting verbose execution, all classes need to have a boolean representing verbose state
     */

}
