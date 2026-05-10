// ActiveServer.java
import java.io.*;
import java.net.*;
import java.time.LocalTime;

public class ActiveServer {
    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(1027);
        System.out.println("Serveur d'activité sur le port 1027");
        while (true) {
            try (Socket client = server.accept()) {
                PrintWriter out = new PrintWriter(client.getOutputStream(), true);
                out.println("Serveur actif, heure locale : " + LocalTime.now());
            }
        }
    }
}