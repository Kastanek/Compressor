package cz.zapoctak;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Standard file writer for project purposes, writes in Little Endian
 */
public class FileWriter implements Closeable {
    private final DataOutputStream stream;

    public FileWriter(File file) throws IOException {
        stream = new DataOutputStream(new FileOutputStream(file));
    }

    /**
     * Writes a byte to file
     *
     * @param b Byte to write
     * @throws IOException Thrown when writing is impossible
     */
    public void writeByte(byte b) throws IOException {
        stream.write(new byte[]{b});
    }

    /**
     * Writes a long in little endian
     *
     * @param l Long to write
     * @throws IOException Thrown when writing is impossible
     */
    public void writeLong(long l) throws IOException {

        ByteBuffer buffer = ByteBuffer.allocate(8);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.putLong(l);
        byte[] bytes = buffer.array();
        stream.write(bytes);
    }

    /**
     * Writes string representation of a number to file
     *
     * @param l Number to write
     * @throws IOException Thrown when writing is impossible
     */
    public void writeNumber(long l) throws IOException {
        stream.writeBytes(String.valueOf(l));
    }

    /**
     * Writes UnicodeSymbol to file
     *
     * @param us UnicodeSymbol to write
     * @throws IOException Thrown when writing is impossible
     */
    public void writeUnicodeSymbol(UnicodeSymbol us) throws IOException {
        stream.writeByte(us.getValue());
    }

    /**
     * Closes the FileWriter's stream
     *
     * @throws IOException Thrown when closing is impossible
     */
    @Override
    public void close() throws IOException {
        stream.close();
    }

}
