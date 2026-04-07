/**
 * Encoder.java
 * Implements the Adaptive Huffman encoding process.
 */
public class Encoder {

    HuffmanTree tree;
    String encodedString = "";

    public Encoder() {
        this.tree = new HuffmanTree();
    }

    public void encode(char symbol){

        if (!tree.isExist(symbol)){
            Node nyt = tree.getNYT();
            encodedString += nyt.code + getShortCode(symbol);
            tree.insert(symbol);
            // System.out.println(encodedString);
            return;
        }

        Node symbol_node = tree.getNodebySymbol(symbol);
        encodedString += symbol_node.code;
        // System.out.println(encodedString);
        tree.updateTree(symbol_node);
    }

    public String getEncodedString() {
        return encodedString;
    }

    private String getShortCode(char symbol) {
        String alphabet = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        int index = alphabet.indexOf(symbol);
        if (index == -1) {
            throw new IllegalArgumentException("Unsupported symbol: " + symbol);
        }
        return String.format("%6s", Integer.toBinaryString(index)).replace(' ', '0');
    }
}