package cz.zapoctak;

/**
 * Thrown when unexpected arguments appear while parsing the command line
 */
public class ParsingException extends Exception {
    public ParsingException(String errorMessage) {
        super(errorMessage);
    }
}