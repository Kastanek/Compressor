package cz.zapoctak;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UnicodeSymbolTest {
    @Test
    void testConstructorAndId() {
        UnicodeSymbol us = new UnicodeSymbol((byte) -128);
        assertEquals(128, us.getId());
    }

    @Test
    void testGetValue() {
        byte value = 65; // ASCII for 'A'
        UnicodeSymbol us = new UnicodeSymbol(value);
        assertEquals(value, us.getValue());
    }

    @Test
    void testGetId() {
        byte value = 97; // ASCII for 'a'
        UnicodeSymbol us = new UnicodeSymbol(value);
        assertEquals(value, us.getId());
    }

    @Test
    void testIsLower() {
        UnicodeSymbol a = new UnicodeSymbol((byte) 'a');
        UnicodeSymbol b = new UnicodeSymbol((byte) 'b');
        assertTrue(a.isLower(b));
        assertFalse(b.isLower(a));
    }

    @Test
    void testIsNumber() {
        UnicodeSymbol number = new UnicodeSymbol((byte) '5');
        assertTrue(UnicodeSymbol.isNumber(number));
        UnicodeSymbol letter = new UnicodeSymbol((byte) 'a');
        assertFalse(UnicodeSymbol.isNumber(letter));
    }

    @Test
    void testIsWhitespace() {
        UnicodeSymbol space = new UnicodeSymbol((byte) ' ');
        assertTrue(UnicodeSymbol.isWhitespace(space));
        UnicodeSymbol letter = new UnicodeSymbol((byte) 'a');
        assertFalse(UnicodeSymbol.isWhitespace(letter));
    }

    @Test
    void testEquals() {
        UnicodeSymbol symbolA1 = new UnicodeSymbol((byte) 'A');
        UnicodeSymbol symbolA2 = new UnicodeSymbol((byte) 'A');
        UnicodeSymbol symbolB = new UnicodeSymbol((byte) 'B');

        assertEquals(symbolA1, symbolA2);
        assertNotEquals(symbolA1, symbolB);
    }
}
