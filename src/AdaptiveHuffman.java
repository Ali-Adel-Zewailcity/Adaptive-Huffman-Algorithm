/**
 * AdaptiveHuffman.java
 * Main driver class for encoding/decoding using Adaptive Huffman algorithm.
 *
 * Run modes:
 *   java AdaptiveHuffman              → console mode (text menu)
 *   java AdaptiveHuffman --visualize  → JavaFX step-by-step visualizer
 *
 * JavaFX VM args required for --visualize:
 *   --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls
 */
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

public class AdaptiveHuffman {

    public static void main(String[] args) {

        // ── Visualizer mode ───────────────────────────────────────────────────
        if (args.length > 0 && args[0].equals("--visualize")) {
            String text = "";

            // If a second argument is provided, treat it as the input text directly
            if (args.length >= 2) {
                text = args[1];

            } else {
                // Otherwise prompt the user in console first, then launch GUI
                Scanner sc = new Scanner(System.in);
                System.out.println("=== Adaptive Huffman Visualizer ===");
                System.out.println("1. Enter text manually");
                System.out.println("2. Read from file");
                System.out.print("Choice: ");
                String choice = sc.nextLine().trim();

                if (choice.equals("2")) {
                    System.out.print("Enter filename: ");
                    String filename = sc.nextLine().trim();
                    try {
                        text = new String(Files.readAllBytes(Paths.get(filename)));
                    } catch (IOException e) {
                        System.out.println("Error reading file: " + e.getMessage());
                        sc.close();
                        return;
                    }
                } else {
                    System.out.print("Enter text to encode: ");
                    text = sc.nextLine();
                }
                sc.close();
            }

            if (text.isEmpty()) {
                System.out.println("Empty input. Exiting.");
                return;
            }

            // Validate: only characters supported by the short-code alphabet
            String alphabet = " abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
            for (char c : text.toCharArray()) {
                if (alphabet.indexOf(c) == -1) {
                    System.out.println("Unsupported character '" + c + "'. "
                            + "Allowed: space, a-z, A-Z.");
                    return;
                }
            }

            System.out.println("Launching visualizer for: \"" + text + "\"");
            HuffmanTreeVisualizer.launch(text);
            return;
        }

        // ── Console mode (original behaviour) ────────────────────────────────
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\nChoose an option:");
            System.out.println("1. Enter text from console");
            System.out.println("2. Read text from file");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            int choice;
            try {
                choice = scanner.nextInt();
            } catch (Exception e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine();
                continue;
            }
            scanner.nextLine();

            String input = "";
            if (choice == 1) {
                System.out.print("Enter text: ");
                input = scanner.nextLine();
            } else if (choice == 2) {
                System.out.print("Enter filename: ");
                String filename = scanner.nextLine();
                try {
                    input = new String(Files.readAllBytes(Paths.get(filename)));
                } catch (IOException e) {
                    System.out.println("Error reading file: " + e.getMessage());
                    continue;
                }
            } else if (choice == 3) {
                break;
            } else {
                System.out.println("Invalid choice. Try again.");
                continue;
            }

            Encoder encoder = new Encoder();
            for (char symbol : input.toCharArray()) {
                encoder.encode(symbol);
            }

            if (choice == 2) {
                System.out.println("Input: " + input);
            }
            System.out.println("Encoded bit stream: " + encoder.getEncodedString());

            Decoder decoder = new Decoder();
            decoder.decode(encoder.getEncodedString());
            System.out.println("Decoded: " + decoder.getDecodedString());
            System.out.println("Match: " + input.equals(decoder.getDecodedString()));
        }
        scanner.close();
    }
}
