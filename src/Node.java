/**
 * Node.java
 * Data structure representing tree nodes in the Adaptive Huffman tree.
 */
public class Node {
    public char symbol;
    public int count;
    public int nodeNumber;
    public String code;
    public Node parent;
    public Node left;
    public Node right;
    public boolean isNYT;

    public Node() {
        this.left = null;
        this.right = null;
        this.code = "";
    }

    public boolean isLeaf() {
        return this.left == null && this.right == null;
    }

    public boolean isRoot() {
        return this.parent == null;
    }

    public void setRoot() {
        this.nodeNumber = 100;
        this.isNYT = true;
        this.count = 0;
        this.parent = null;
        this.code = "";
    }

    public void setSymbolNode(char symbol, int nodeNumber, Node parentNode) {
        this.symbol = symbol;
        this.nodeNumber = nodeNumber;
        this.isNYT = false;
        this.count = 1;
        this.parent = parentNode;
        this.code = "";
    }

    public void setNYT(int nodeNumber, Node parentNode) {
        this.nodeNumber = nodeNumber;
        this.isNYT = true;
        this.parent = parentNode;
        this.code = "";
    }

}