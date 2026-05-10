// PeriodicClient.java
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class PeriodicClient {
    public static void main(String[] args) throws IOException {
        Socket socket = new Socket("localhost", 1027);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // Envoi de la première requête
        out.println("START");
        System.out.println("Requête envoyée, réception des messages périodiques...");

        // Lecture des messages périodiques dans un thread
        new Thread(() -> {
            try {
                String msg;
                while ((msg = in.readLine()) != null) {
                    System.out.println(msg);
                }
            } catch (IOException e) {
                System.out.println("Fin de la réception.");
            }
        }).start();

        // L'utilisateur tape "stop" pour arrêter
        Scanner scanner = new Scanner(System.in);
        while (!scanner.nextLine().equalsIgnoreCase("stop")) {}
        socket.close();
        scanner.close();
    }
}