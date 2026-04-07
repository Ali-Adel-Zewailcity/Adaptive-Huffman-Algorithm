# Adaptive Huffman Coding

This project implements the Adaptive Huffman Coding algorithm in Java. Unlike static Huffman coding, where the entire symbol probability distribution must be known before encoding begins, the adaptive variant builds and updates the Huffman tree on-the-fly, one symbol at a time. Both the encoder and decoder maintain identical, synchronized trees without any prior communication of frequency tables.

## Features

* **Supported Alphabet**: Encodes text drawn from a 53-symbol alphabet, including space, lowercase letters (a–z), and uppercase letters (A–Z).
* **Console-Mode**: Supports console-mode encoding and decoding with round-trip verification.
* **Compression Effectiveness**: Repeated characters are compressed significantly; for example, the nine-character string "ABCCCAAAA" compresses from 72 bits to 33 bits, demonstrating the algorithm's adaptivity.
* **JavaFX Visualizer**: Includes a step-by-step graphical visualizer that renders each tree state as encoding progresses.

---

## Project Structure

The project is structured into core components for tree management, encoding, decoding, and visualization:

* **`src/AdaptiveHuffman.java`**: The main driver and entry point that connects everything.
* **`src/Node.java`**: Represents the tree node data structure.
* **`src/HuffmanTree.java`**: Handles tree construction, swap logic, and update propagation.
* **`src/Encoder.java`**: Manages the Adaptive Huffman encoding process.
* **`src/Decoder.java`**: Manages the Adaptive Huffman decoding process.
* **`test/AdaptiveHuffmanTest.java`**: The unit test suite containing twelve automated tests.
* **`visualization/HuffmanTreeVisualizer.java`**: The JavaFX step-by-step visualizer.

---

## Getting Started

### Compiling the Project
To compile all the source and test files, run the following command:
\`\`\`bash
javac src/*.java test/*.java -d out/
\`\`\`

### Running the Tests
To execute the automated unit test suite, run:
\`\`\`bash
java -cp out AdaptiveHuffmanTest
\`\`\`

### Running the Visualizer
To launch the visualizer mode, ensure you have the JavaFX SDK configured and run:
\`\`\`bash
java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls AdaptiveHuffman --visualize "aacbdad"
\`\`\`

---

## Visualizer

The JavaFX visualizer is a bonus feature that acts as an educational tool to understand how the Adaptive Huffman tree evolves during encoding. 

**Key Features of the Visualizer:**
* **Step-by-step rendering**: The tree redraws after every character is encoded, allowing the user to observe each insertion and swap.
* **Node annotations**: Each node displays its symbol (or NYT), current count, node number, and binary code.
* **Swap highlights**: Nodes involved in a sibling-property swap are briefly highlighted to make the rebalancing visible.
* **Navigation controls**: Previous / Next buttons let the user step forward and backward through the encoding history.
