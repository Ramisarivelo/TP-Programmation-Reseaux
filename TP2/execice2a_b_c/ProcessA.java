// ProcessA.java
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ProcessA {
    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 1027);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {
            String line;
            while (!(line = scanner.nextLine()).equalsIgnoreCase("stop")) {
                out.println(line);
            }
            out.println("stop"); // envoi du signal d'arrêt
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}