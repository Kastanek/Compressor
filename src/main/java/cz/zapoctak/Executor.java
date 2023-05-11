package cz.zapoctak;


/**
 * An interface that all Encoding/Decoding classes have to implement
 */
public interface Executor {
    /**
     * The main method for executing compression/decompression algorithms
     * @throws AlgorithmExecutionException Thrown whenever any error occurs
     */
    void execute() throws AlgorithmExecutionException;

    /**
     * Setting verbose execution, all classes need to have a boolean representing verbose state
     */
    void setVerbose();
}
