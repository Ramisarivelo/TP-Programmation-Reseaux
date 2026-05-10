// FileCopy.java
import java.io.*;
import java.util.Scanner;

public class FileCopy {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Fichier source (in) : ");
        String inFile = scanner.nextLine();
        System.out.print("Fichier destination (out) : ");
        String outFile = scanner.nextLine();
        scanner.close();

        try (BufferedReader reader = new BufferedReader(new FileReader(inFile));
             PrintStream writer = new PrintStream(new FileOutputStream(outFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                writer.println(line);
            }
            System.out.println("Copie terminée.");
        } catch (IOException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }
}