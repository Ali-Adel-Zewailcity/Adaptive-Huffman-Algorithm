/**
 * AdaptiveHuffman.java
 * Main driver class for encoding/decoding using Adaptive Huffman algorithm.
 */
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

public class AdaptiveHuffman {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("Choose an option:");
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
            
            if (choice == 2){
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
