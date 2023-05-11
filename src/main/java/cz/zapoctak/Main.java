package cz.zapoctak;

/**
 * Main class with the main() method
 */
public class Main {
    /**
     * Declares available options, parser and invokes command line algorithm
     *
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        Parser parser = new Parser();
        parser.addCommandOption('e', "compresses input file using Huffman coding", "[inputFile] <outputFile>");
        parser.addCommandOption('d', "decompresses input file using Huffman coding", "[inputFile] <outputFile>");
        parser.addCommandOption('r', "compresses input file using Run-length encoding", "[inputFile] <outputFile>");
        parser.addCommandOption('l', "decompresses input file using Run-length encoding", "[inputFile] <outputFile>");
        parser.addTag('v', "verbose output", "");
        parser.addTag('h', "prints help message", "");
        try {
            parser.parse(args);
        } catch (ParsingException ex) {
            System.out.println(ex.getMessage());
            System.exit(0);
        }
        try {
            parser.getCommand().execute();
        }
        catch(AlgorithmExecutionException ex){
            System.out.println(ex.getMessage());
        }
    }
}
