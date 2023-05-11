package cz.zapoctak;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Huffman encoding algorithm holder
 */
public class HuffmanEncoding implements Executor {
    private HuffmanTree tree;
    private final File inputFile;
    private final File outputFile;
    private boolean verbose;

    public HuffmanEncoding(File inputFile, File outputFile) {
        this.inputFile = inputFile;
        this.outputFile = outputFile;
    }

    public HuffmanEncoding(File inputFile) {
        this.inputFile = inputFile;
        String fileName = inputFile.getAbsolutePath();
        this.outputFile = new File(fileName + ".huff");
    }

    /**
     * Executes Huffman compression
     */
    @Override
    public void execute() throws AlgorithmExecutionException {
        if (!inputFile.exists()) {
            throw new AlgorithmExecutionException("Provided file does not exist");
        }
        if (inputFile.length() == 0) {
            throw new AlgorithmExecutionException("Provided file is empty");
        }
        //try-with-resources
        try (FileReader reader = new FileReader(inputFile)) {
            tree = new HuffmanTree(getSymbolsFrequency(reader));
        } catch (IOException ex) {
            throw new AlgorithmExecutionException("Error occurred while loading symbols frequencies");
        }
        //try-with-resources
        try (FileReader reader = new FileReader(inputFile);
             FileWriter writer = new FileWriter(outputFile)) {
            encode(reader, writer);
        } catch (IOException ex) {
            throw new AlgorithmExecutionException("Error occurred during the execution of the algorithm");
        }
        if (verbose) {
            long inputSize = inputFile.length();
            long outputSize = outputFile.length();
            System.out.println("The input" + " \"" + inputFile.getName() + "\" " + " file size was: " + inputSize + " B");
            System.out.println("The output file" + " \"" + outputFile.getName() + "\" " + "size is: " + outputSize + " B");
            if (inputSize > outputSize) {

                double percentage = 100d * (double) inputSize / (double) outputSize - 100;
                System.out.println("The file size has been reduced by: " + String.format("%.2f", percentage) + "%");
            } else {
                double percentage = 100d * (double) outputSize / (double) inputSize - 100;
                System.out.println("The file size hasn't been reduced, it has been enlarged by: " + String.format("%.2f", percentage) + " %");
            }
        }
    }


    /**
     * Sets verbose output
     */
    @Override
    public void setVerbose() {
        verbose = true;
    }

    /**
     * Counts symbols frequency for each character in the input file
     *
     * @return Array where index is unicode of the symbol and value is number of occurrences
     */
    private long[] getSymbolsFrequency(FileReader reader) throws IOException {
        long[] frequencies = new long[256]; //unicode is 0-255
        UnicodeSymbol symbol;
        while (reader.canRead()) {
            symbol = reader.readUnicodeSymbol();
            frequencies[symbol.id] += 1;
        }
        return frequencies;

    }

    /**
     * Method that does the encoding from input file to output file
     *
     * @throws IOException Thrown when reading or writing is impossible
     */
    private void encode(FileReader reader, FileWriter writer) throws IOException {

        long head = 0x66667D6D7C75687BL;
        // head that marks the output file as Huffman Encoded
        writer.writeLong(head);

        //recursively writing the tree prefix representation into the file
        tree.writePrefixToFile(writer);

        // 8 zero bytes marking the end of tree representation
        writer.writeLong(0);

        ArrayList<Boolean>[] symbolsCoding = tree.getSymbolsCoding();
        UnicodeSymbol symbol;
        ArrayList<Boolean> oneByte = new ArrayList<>();
        while (reader.canRead()) {
            symbol = reader.readUnicodeSymbol();
            for (boolean bit : symbolsCoding[symbol.getId()]) {
                if (oneByte.size() < 8)
                    oneByte.add(bit);
                else {
                    writer.writeByte(countByte(oneByte));
                    oneByte.clear();
                    oneByte.add(bit);
                }
            }
        }
        if (oneByte.size() > 0) {
            writer.writeByte(countByte(oneByte));
        }

    }


    /**
     * Determines byte value that has to be written to output file based on Huffman encoding rules
     *
     * @param coding ArrayList of boolean values representing each bit of the byte
     * @return byte to write to the output file
     */
    private byte countByte(ArrayList<Boolean> coding) {
        byte result = 0;
        byte pos = 0;
        for (boolean bit : coding) {
            if (bit)
                result |= 1 << pos;
            pos++;
        }
        return result;
    }
}
