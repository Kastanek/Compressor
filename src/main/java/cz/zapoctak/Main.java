package cz.zapoctak;

import java.io.File;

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
        parser.addStrategyOption(new HuffmanEncoding(), 'e', "compresses input file using Huffman coding", "[inputFile] <outputFile>");
        parser.addStrategyOption(new HuffmanDecoding(), 'd', "decompresses input file using Huffman coding", "[inputFile] <outputFile>");
        parser.addStrategyOption(new RunLengthEncoding(), 'r', "compresses input file using Run-length encoding", "[inputFile] <outputFile>");
        parser.addStrategyOption(new RunLengthDecoding(), 'l', "decompresses input file using Run-length encoding", "[inputFile] <outputFile>");
        parser.addTag('v', "verbose output", "");
        parser.addTag('h', "prints help message", "");


        CompressionStrategyContext context = new CompressionStrategyContext();
        try {
            parser.parse(args);
        } catch (ParsingException e) {
            System.out.println(e.getMessage());
            System.out.println();
            parser.printHelp();
            return;
        }
        File inputFile = parser.getInputFile();
        File outputFile = parser.getOutputFile();
        context.setStrategy(parser.getStrategy());
        try {
            context.executeStrategy(inputFile, outputFile);
        } catch (AlgorithmExecutionException e) {
            System.out.println(e.getMessage());
            return;
        }

        if (parser.isVerbose()) {
            long inputSize = inputFile.length();
            long outputSize = outputFile.length();
            System.out.println("The input" + " \"" + inputFile.getName() + "\" " + " file size was: " + inputSize + " B");
            System.out.println("The output file" + " \"" + outputFile.getName() + "\" " + "size is: " + outputSize + " B");
            if (inputSize > outputSize) {
                double percentage = 100d * (double) inputSize / (double) outputSize - 100;
                System.out.println("The file size has been reduced by: " + String.format("%.2f", percentage) + "%");
            } else {
                double percentage = 100d * (double) outputSize / (double) inputSize - 100;
                System.out.println("The file size has been enlarged by: " + String.format("%.2f", percentage) + " %");

            }
        }
    }
}
