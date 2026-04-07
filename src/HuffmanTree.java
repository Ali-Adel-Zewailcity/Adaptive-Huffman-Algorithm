import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;

/**
 * HuffmanTree.java
 * Handles Adaptive Huffman tree construction and updates.
 */
public class HuffmanTree {

    public Node root;
    public HashMap<Character, Node> nodes;

    public HuffmanTree() {
        this.root = new Node();
        this.root.setRoot();
        this.nodes = new HashMap<>();
        this.nodes.put('\0', this.root);
    }

    public boolean isExist(char symbol) {
        return nodes.containsKey(symbol);
    }

    public void insert(char symbol) {

        Node nyt = nodes.get('\0');
        Node newNyt = new Node();
        newNyt.setNYT(nyt.nodeNumber - 2, nyt);

        Node symbolNode = new Node();
        symbolNode.setSymbolNode(symbol, nyt.nodeNumber-1, nyt);
        nyt.left = newNyt;
        nyt.right = symbolNode;
        nyt.isNYT = false;
        nyt.count = 1;
        nodes.remove('\0');
        nodes.put('\0', newNyt);
        nodes.put(symbol, symbolNode);
        newNyt.code = nyt.code + "0";
        symbolNode.code = nyt.code + "1";

        updateTree(nyt.parent);
    }

    private void updateNodesNumbers() {
        int number = 101;
        Queue<Node> queue = new LinkedList<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            Node current = queue.poll();
            current.nodeNumber = number--;
            if (current.right != null)
                queue.add(current.right);
            if (current.left != null)
                queue.add(current.left);
        }
    }

    public void updateNodesCodes() {
        Queue<Node> queue = new LinkedList<>();
        root.code = "";
        queue.add(root);
        while (!queue.isEmpty()) {
            Node current = queue.poll();
            if (current.left != null) {
                current.left.code = current.code + "0";
                queue.add(current.left);
            }
            if (current.right != null) {
                current.right.code = current.code + "1";
                queue.add(current.right);
            }
        }
    }

    private boolean isAncestor(Node ancestor, Node node) {
        Node current = node.parent;
        while (current != null) {
            if (current == ancestor)
                return true;
            current = current.parent;
        }
        return false;
    }

    public Node checkSwap(Node node) {
        if (node.isRoot())
            return null;

        Queue<Node> queue = new LinkedList<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            Node candidate = queue.poll();

            if (candidate == node)
                return null;

            if (candidate.count <= node.count && !isAncestor(candidate, node))
                return candidate;

            if (candidate.right != null)
                queue.add(candidate.right);
            if (candidate.left != null)
                queue.add(candidate.left);
        }

        return null;
    }

    public void swapNodes(Node node1, Node node2) {
        Node parent1 = node1.parent;
        Node parent2 = node2.parent;

        if (parent1 == null || parent2 == null)
            return;

        if (parent1 == parent2) {
            if (parent1.left == node1 && parent1.right == node2) {
                parent1.left = node2;
                parent1.right = node1;
            } else if (parent1.left == node2 && parent1.right == node1) {
                parent1.left = node1;
                parent1.right = node2;
            }
        } else {

            if (parent1.left == node1)
                parent1.left = node2;
            else
                parent1.right = node2;

            if (parent2.left == node2)
                parent2.left = node1;
            else
                parent2.right = node1;

            node1.parent = parent2;
            node2.parent = parent1;
        }

        updateNodesNumbers();
    }

    public Node getNodebySymbol(char symbol) {
        return nodes.get(symbol);
    }

    public Node getNYT(){
        return nodes.get('\0');
    }

    public Node getNodebyCode(String code) {
        Node current = root;
        for (char bit : code.toCharArray()) {
            if (current == null)
                return null;
            if (bit == '0')
                current = current.left; // 0 → go left
            else
                current = current.right; // 1 → go right
        }
        return current;
    }

    public void updateTree(Node node) {
        while (node != null) {
            Node swapNode = checkSwap(node);
            if (swapNode != null)
                swapNodes(node, swapNode);
            node.count++;
            node = node.parent;
        }

        updateNodesCodes();
    }
}