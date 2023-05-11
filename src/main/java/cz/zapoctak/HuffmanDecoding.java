package cz.zapoctak;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Huffman decoding algorithm holder
 */
public class HuffmanDecoding implements Executor {
    private HuffmanTree tree;
    private final ArrayList<Long> prefixRepresentation = new ArrayList<>();
    private final File outputFile;
    private final File inputFile;
    boolean verbose;
    private int pos = 0;

    /**
     * Constructor taking only input file, output file is made by default
     *
     * @param inputFile input file
     */
    public HuffmanDecoding(File inputFile) {
        this.inputFile = inputFile;
        String inputFileName = inputFile.getAbsolutePath();
        outputFile = inputFile.getName().endsWith(".huff") ? new File(inputFileName.substring(0, inputFileName.length() - 5))
                : new File(inputFile.getAbsolutePath() + ".out");

    }

    /**
     * Constructor taking input file and output file
     *
     * @param inputFile  input file
     * @param outputFile output file
     */
    public HuffmanDecoding(File inputFile, File outputFile) {

        this.inputFile = inputFile;
        this.outputFile = outputFile;
    }

    /**
     * Executes Huffman decompression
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
        try (FileReader reader = new FileReader(inputFile);
             FileWriter writer = new FileWriter(outputFile)) {
            headCheck(reader);
            loadPrefix(reader);
            tree = new HuffmanTree(Insert());
            Decode(reader, writer);
        } catch (IOException ex) {
            throw new AlgorithmExecutionException("Error occurred during the execution of the algorithm");
        }
        if (verbose) {
            System.out.println("The input file" + " \"" + inputFile.getName() + "\" was successfully decompressed to file " + "\"" + outputFile.getName() + "\"");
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
     * Decoding a file encoded by Huffman encoding
     *
     * @throws IOException Thrown when reading is impossible
     */
    private void Decode(FileReader reader, FileWriter writer) throws IOException {
        byte coding;
        long writtenSymbols = 0;
        Node n = tree.getRoot();
        while (writtenSymbols != tree.getNumberOfSymbols()) {
            coding = reader.readByte();
            for (int i = 0; i < 8; i++) {
                if (writtenSymbols == tree.getNumberOfSymbols())
                    break;
                if (((coding >> (i)) & 1) == 0) {
                    n = n.getLeft();
                } else if (((coding >> (i)) & 1) == 1) {
                    n = n.getRight();
                }

                if (n instanceof LeaveNode) {
                    writer.writeUnicodeSymbol(((LeaveNode) n).getSymbol());
                    writtenSymbols++;
                    n = tree.getRoot();
                }
            }
        }
    }

    /**
     * Checks whether the 8 byte head mandatory for Huffman encoded files is present
     *
     * @throws IOException Thrown when reading is impossible
     */
    private void headCheck(FileReader reader) throws AlgorithmExecutionException, IOException {
        long read = reader.readLong();
        long head = 0x66667D6D7C75687BL;
        if (head != read) {
            throw new AlgorithmExecutionException("Incorrect file format");
        }
    }

    /**
     * Loads prefix representation of coded nodes from the input file
     *
     * @throws IOException Thrown when reading is impossible
     */
    private void loadPrefix(FileReader reader) throws IOException {
        long node;
        while ((node = reader.readLong()) != 0) {
            prefixRepresentation.add(node);
        }
    }

    /**
     * Recursively builds the root node of a Huffman tree
     *
     * @return Root node of a Huffman tree
     */
    private Node Insert() {
        long node;
        UnicodeSymbol symbol;
        long balance;
        if (pos >= prefixRepresentation.size())
            return null;
        node = prefixRepresentation.get(pos);
        balance = (node << 8) >> 9;
        pos++;
        if ((node & 1) == 1) {
            symbol = new UnicodeSymbol((byte) (node >> 56));
            return new LeaveNode(symbol, balance);
        }
        return new InnerNode(balance, Insert(), Insert());
    }

}

