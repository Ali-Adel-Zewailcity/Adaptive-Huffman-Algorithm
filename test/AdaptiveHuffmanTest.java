/**
 * AdaptiveHuffmanTest.java
 * Unit tests for Adaptive Huffman encoding/decoding verification.
 */
public class AdaptiveHuffmanTest {

    public static void main(String[] args) {
        System.out.println("Running Adaptive Huffman tests...");

        int failures = 0;
        failures += runTest("single lowercase new symbol", AdaptiveHuffmanTest::testSingleLowercase);
        failures += runTest("repeat same symbol", AdaptiveHuffmanTest::testRepeatSymbol);
        failures += runTest("uppercase and lowercase distinct", AdaptiveHuffmanTest::testUpperLowerDistinct);
        failures += runTest("multiple new symbols", AdaptiveHuffmanTest::testMultipleNewSymbols);

        if (failures == 0) {
            System.out.println("All encoder tests passed.");
        } else {
            System.err.println(failures + " encoder test(s) failed.");
            System.exit(1);
        }
    }

    private static int runTest(String name, Runnable test) {
        try {
            test.run();
            System.out.println("\033[32mPASS\033[0m: " + name);
            return 0;
        } catch (AssertionError e) {
            System.err.println("\033[31mFAIL\033[0m: " + name + " - " + e.getMessage());
            return 1;
        }
    }

    private static void testSingleLowercase() {
        Encoder encoder = new Encoder();
        encoder.encode('a');
        assertEquals("Expected first lowercase symbol to use NYT short code", "000001", encoder.getEncodedString());
    }

    private static void testRepeatSymbol() {
        Encoder encoder = new Encoder();
        encoder.encode('a');
        encoder.encode('a');
        assertEquals("Expected repeated symbol to use existing node code", "0000011", encoder.getEncodedString());
    }

    private static void testUpperLowerDistinct() {
        Encoder encoder = new Encoder();
        encoder.encode('a');
        encoder.encode('A');
        assertEquals("Expected uppercase A to have a distinct short code from lowercase a", "0000010011011", encoder.getEncodedString());
    }

    private static void testMultipleNewSymbols() {
        Encoder encoder = new Encoder();
        encoder.encode(' ');
        encoder.encode('a');
        encoder.encode('B');
        assertEquals("Expected multiple new symbols to encode in sequence",
            "000000000000100011100", encoder.getEncodedString());
    }

    private static void assertEquals(String message, String expected, String actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + " - expected='" + expected + "' actual='" + actual + "'");
        }
    }
}
