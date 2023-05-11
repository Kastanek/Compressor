package cz.zapoctak;

import java.io.File;
import java.io.IOException;

/**
 * Run-length decoding algorithm holder
 */
public class RunLengthDecoding extends CompressionStrategy {

    public RunLengthDecoding() {

    }



    /**
     * Executes Run-length decompression
     */
    @Override
    public void execute(File inputFile, File outputFile)throws AlgorithmExecutionException {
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
