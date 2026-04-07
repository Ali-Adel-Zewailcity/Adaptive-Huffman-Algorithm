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
        failures += runTest("Expected Lecture example encoding", AdaptiveHuffmanTest::testLectureExample);
        failures += runTest("Expected Lab example encoding", AdaptiveHuffmanTest::testLabExample);
        failures += runTest("decoder single lowercase", AdaptiveHuffmanTest::testDecoderSingleLowercase);
        failures += runTest("decoder repeat symbol", AdaptiveHuffmanTest::testDecoderRepeatSymbol);
        failures += runTest("decoder upper/lower distinct", AdaptiveHuffmanTest::testDecoderUpperLowerDistinct);
        failures += runTest("decoder multiple new symbols", AdaptiveHuffmanTest::testDecoderMultipleNewSymbols);
        failures += runTest("decoder lecture example", AdaptiveHuffmanTest::testDecoderLectureExample);
        failures += runTest("decoder lab example", AdaptiveHuffmanTest::testDecoderLabExample);

        if (failures == 0) {
            System.out.println("All Huffman tests passed.");
        } else {
            System.err.println(failures + " Huffman test(s) failed.");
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

    private static void testLectureExample() {
        Encoder encoder = new Encoder();
        String plaintext = "ABCCCAAAA";
        for (char i : plaintext.toCharArray())
            encoder.encode(i);
        assertEquals("Expected Lecture example encoding",
            "011011001110000011101101000101110", encoder.getEncodedString());
    }

    private static void testLabExample() {
        Encoder encoder = new Encoder();
        String plaintext = "aacbdad";
        for (char i : plaintext.toCharArray())
            encoder.encode(i);
        assertEquals("Expected Lab example encoding",
            "000001100000110000001000000010001101", encoder.getEncodedString());
    }

    private static void testDecoderSingleLowercase() {
        Encoder encoder = new Encoder();
        encoder.encode('a');
        Decoder decoder = new Decoder();
        decoder.decode(encoder.getEncodedString());
        assertEquals("Expected decoder to restore single lowercase symbol", "a", decoder.getDecodedString());
    }

    private static void testDecoderRepeatSymbol() {
        Encoder encoder = new Encoder();
        encoder.encode('a');
        encoder.encode('a');
        Decoder decoder = new Decoder();
        decoder.decode(encoder.getEncodedString());
        assertEquals("Expected decoder to restore repeated symbol sequence", "aa", decoder.getDecodedString());
    }

    private static void testDecoderUpperLowerDistinct() {
        Encoder encoder = new Encoder();
        encoder.encode('a');
        encoder.encode('A');
        Decoder decoder = new Decoder();
        decoder.decode(encoder.getEncodedString());
        assertEquals("Expected decoder to restore upper/lower distinct symbols", "aA", decoder.getDecodedString());
    }

    private static void testDecoderMultipleNewSymbols() {
        Encoder encoder = new Encoder();
        encoder.encode(' ');
        encoder.encode('a');
        encoder.encode('B');
        Decoder decoder = new Decoder();
        decoder.decode(encoder.getEncodedString());
        assertEquals("Expected decoder to restore multiple new symbols", " aB", decoder.getDecodedString());
    }

    private static void testDecoderLectureExample() {
        Encoder encoder = new Encoder();
        String plaintext = "ABCCCAAAA";
        for (char i : plaintext.toCharArray())
            encoder.encode(i);
        Decoder decoder = new Decoder();
        decoder.decode(encoder.getEncodedString());
        assertEquals("Expected decoder to restore lecture example text", plaintext, decoder.getDecodedString());
    }

    private static void testDecoderLabExample() {
        Encoder encoder = new Encoder();
        String plaintext = "aacbdad";
        for (char i : plaintext.toCharArray())
            encoder.encode(i);
        Decoder decoder = new Decoder();
        decoder.decode(encoder.getEncodedString());
        assertEquals("Expected decoder to restore lab example text", plaintext, decoder.getDecodedString());
    }

    private static void assertEquals(String message, String expected, String actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + " - expected='" + expected + "' actual='" + actual + "'");
        }
    }
}
