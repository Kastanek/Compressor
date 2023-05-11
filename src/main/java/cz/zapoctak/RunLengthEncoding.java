package cz.zapoctak;

import java.io.File;
import java.io.IOException;

/**
 * Run-length encoding algorithm holder
 */
public class RunLengthEncoding implements Executor {
    private final File inputFile;
    private final File outputFile;
    boolean verbose;

    public RunLengthEncoding(File inputFile, File outputFile) {
        this.inputFile = inputFile;
        this.outputFile = outputFile;
        verbose = false;
    }

    public RunLengthEncoding(File inputFile) {
        this.inputFile = inputFile;
        this.outputFile = new File(inputFile.getAbsolutePath() + ".out");
    }

    /**
     * Executes Run-length compression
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
            encode(reader, writer);
        } catch (IOException e) {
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
     * Encodes input file with Run-length encoding
     *
     * @throws IOException Thrown when reading writing is impossible
     */
    private void encode(FileReader reader, FileWriter writer) throws IOException, AlgorithmExecutionException {
        UnicodeSymbol symbol;
        UnicodeSymbol next = null;
        while (reader.canRead()) {
            symbol = next == null ? reader.readUnicodeSymbol() : next;
            long count = 1;
            while (reader.canRead()) {
                next = new UnicodeSymbol(reader.readByte());
                if (UnicodeSymbol.isNumber(next) || UnicodeSymbol.isNumber(symbol)) {
                    throw new AlgorithmExecutionException("Number can't be present in Run-length encoding");
                }
                if (next.equals(symbol))
                    count++;
                else break;
            }
            writer.writeByte(symbol.getValue());
            writer.writeNumber(count);
        }
    }

}


