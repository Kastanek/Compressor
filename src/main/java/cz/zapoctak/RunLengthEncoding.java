package cz.zapoctak;

import java.io.File;
import java.io.IOException;

/**
 * Run-length encoding algorithm holder
 */
public class RunLengthEncoding extends CompressionStrategy {

    public RunLengthEncoding() {

    }

    /**
     * Executes Run-length compression
     */
    @Override
    public void execute(File inputFile,File outputFile) throws AlgorithmExecutionException {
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


