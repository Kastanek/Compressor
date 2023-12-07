package cz.zapoctak;

/**
 * Represents standard Unicode symbol
 * Values from 0-255
 * Stored in byte, needs to be reevaluated for using as a key in arrays (index is symbol's code)
 * Java does not support unsigned ValueTypes
 */
public class UnicodeSymbol {
    private final byte value;
    int id;

    /**
     * Accepts a byte (-128 to 127) and saves the representation with its unicode code (id)
     *
     * @param b unicode byte value in signed byte representation
     */
    public UnicodeSymbol(byte b) {
        value = b;
        id = b < 0 ? b + 256 : b;
    }

    /**
     * Gets byte value
     *
     * @return byte value
     */
    public byte getValue() {
        return value;
    }

    /**
     * Gets unicode official number
     *
     * @return unicode int symbol representation
     */
    public int getId() {
        return id;
    }

    /**
     * Determines whether this UnicodeSymbol is lower than parameter
     *
     * @param us UnicodeSymbol to compare
     * @return true if this symbol has lower unicode code
     */
    public boolean isLower(UnicodeSymbol us) {
        return this.id < us.getId();
    }

    /**
     * Determines whether Unicode symbol is a digit between 0-9
     *
     * @return True if UnicodeSymbol is a digit
     */
    public static boolean isNumber(UnicodeSymbol us) {
        return (us.value > 47) && (us.value < 58);
    }

    public static boolean isWhitespace(UnicodeSymbol us){
        return Character.isWhitespace(us.value);
    }
    /**
     * Determines whether two objects are the same
     *
     * @param obj Object to compare
     * @return True if object is UnicodeSymbol and has the same value
     */
    @Override
    public boolean equals(Object obj) {
        if (obj instanceof UnicodeSymbol)
            return this.getValue() == ((UnicodeSymbol) (obj)).getValue();
        return false;
    }
}
