package cz.zapoctak;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Standard file reader for project purposes, reads in Little Endian
 */
public class FileReader implements Closeable {
    private final DataInputStream stream;

    public FileReader(File file) throws IOException {
        stream = new DataInputStream(new FileInputStream(file));
    }

    /**
     * Reads long in Little Endian
     *
     * @return Little Endian long from file
     * @throws IOException Thrown when reading is impossible
     */
    public long readLong() throws IOException {

        ByteBuffer buffer = ByteBuffer.allocate(8);
        buffer.order(ByteOrder.BIG_ENDIAN);
        byte[] order = new byte[8];
        for (int i = 7; i >= 0; i--) {
            order[i] = stream.readByte();
        }
        buffer.put(order);
        return buffer.getLong(0);
    }

    /**
     * Reads a byte stored as a UnicodeSymbol
     *
     * @return New UnicodeSymbol instance
     * @throws IOException Thrown when reading is impossible
     */
    public UnicodeSymbol readUnicodeSymbol() throws IOException {
        return new UnicodeSymbol(stream.readByte());
    }

    /**
     * Reads a byte
     *
     * @return Byte read from file
     * @throws IOException Thrown when reading is impossible
     */
    public byte readByte() throws IOException {

        return stream.readByte();
    }


    /**
     * Determines whether there are any bytes to read from file
     *
     * @return true if calling any read*() method is possible
     * @throws IOException Thrown
     */
    public boolean canRead() throws IOException {
        return stream.available() > 0;
    }

    /**
     * Closes the FileReader's input stream
     *
     * @throws IOException Thrown when closing is impossible
     */
    @Override
    public void close() throws IOException {
        stream.close();
    }
}