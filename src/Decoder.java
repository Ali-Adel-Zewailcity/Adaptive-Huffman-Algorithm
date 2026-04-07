/**
 * Decoder.java
 * Implements the Adaptive Huffman decoding process.
 */
public class Decoder {

    HuffmanTree tree;
    String decodedString = "";

    public Decoder() {
        this.tree = new HuffmanTree();
    }

    public void decode(String encoded) {
        int i = 0;
        while (i < encoded.length()) {
            Node current = tree.root;
            while (!current.isLeaf() && i < encoded.length()) {
                char bit = encoded.charAt(i++);
                if (bit == '0') {
                    current = current.left;
                } else {
                    current = current.right;
                }
            }
            if (current.isNYT) {
                // read next 6 bits
                String shortCode = encoded.substring(i, i + 6);
                i += 6;
                char symbol = getSymbolFromShortCode(shortCode);
                decodedString += symbol;
                tree.insert(symbol);
            } else {
                decodedString += current.symbol;
                tree.updateTree(current);
            }
        }
    }

    public String getDecodedString() {
        return decodedString;
    }

    private char getSymbolFromShortCode(String shortCode) {
        int index = Integer.parseInt(shortCode, 2);
        String alphabet = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        return alphabet.charAt(index);
    }
}
