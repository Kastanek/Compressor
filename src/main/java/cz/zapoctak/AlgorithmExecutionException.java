package cz.zapoctak;

/**
 * Thrown when compression/decompression fails
 */
public class AlgorithmExecutionException extends Exception {
    public AlgorithmExecutionException(String errorMessage) {
        super(errorMessage);
    }
}
