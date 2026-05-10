// ChatClient.java
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatClient {
    public static void main(String[] args) throws IOException {
        Socket socket = new Socket("localhost", 1027);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // Thread pour recevoir les messages du serveur
        new Thread(() -> {
            try {
                String msg;
                while ((msg = in.readLine()) != null) {
                    System.out.println("Message : " + msg);
                }
            } catch (IOException e) {
                System.out.println("Connexion perdue.");
            }
        }).start();

        // Envoi des messages depuis le clavier
        Scanner scanner = new Scanner(System.in);
        String line;
        while (!(line = scanner.nextLine()).equalsIgnoreCase("stop")) {
            out.println(line);
        }
        socket.close();
        scanner.close();
    }
}