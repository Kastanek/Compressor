package cz.zapoctak;

import java.io.File;
import java.io.IOException;

/**
 * Run-length decoding algorithm holder
 */
public class RunLengthDecoding implements Executor {
    private final File inputFile;
    private final File outputFile;
    boolean verbose;

    public RunLengthDecoding(File inputFile, File outputFile) {
        this.inputFile = inputFile;
        this.outputFile = outputFile;
        verbose = false;
    }

    public RunLengthDecoding(File inputFile) {
        this.inputFile = inputFile;
        this.outputFile = new File(inputFile.getAbsolutePath() + ".out");
    }

    /**
     * Executes Run-length decompression
     */
    @Override
    public void execute()throws AlgorithmExecutionException {
        if (!inputFile.exists()) {
            throw new AlgorithmExecutionException("Provided file does not exist");
        }
        if (inputFile.length() == 0) {
            throw new AlgorithmExecutionException("Provided file is empty");
        }
        //try-with-resources
        try (FileReader reader = new FileReader(inputFile);
             FileWriter writer = new FileWriter(outputFile)) {
            decode(reader,writer);
        }
        catch(IOException ex){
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
     * Decodes a file encoded by Huffman encoding
     *
     * @throws IOException Thrown when reading or writing is impossible
     */
    private void decode(FileReader reader,FileWriter writer) throws IOException,NumberFormatException {
            StringBuilder sb = new StringBuilder();
            UnicodeSymbol symbol;
            UnicodeSymbol count = null;
            long range;
            symbol = reader.readUnicodeSymbol();
            while (reader.canRead()) {
                while (reader.canRead()) {
                    count = reader.readUnicodeSymbol();
                    if (UnicodeSymbol.isNumber(count))
                        sb.append((char) count.getValue());
                    else
                        break;
                }
                range = Long.parseLong(sb.toString());
                for (int i = 0; i < range; i++) {
                    writer.writeUnicodeSymbol(symbol);
                }
                sb.setLength(0);
                symbol = count;
            }
        }

}
