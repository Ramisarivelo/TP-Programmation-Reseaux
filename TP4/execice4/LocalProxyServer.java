// LocalProxyServer.java
import java.io.*;
import java.net.*;

public class LocalProxyServer {
    public static void main(String[] args) throws IOException {
        ServerSocket proxySocket = new ServerSocket(1026);
        System.out.println("Proxy en attente sur le port 1026");
        while (true) {
            Socket client = proxySocket.accept();
            new Thread(() -> handleClient(client)).start();
        }
    }

    private static void handleClient(Socket client) {
        try (BufferedReader clientIn = new BufferedReader(new InputStreamReader(client.getInputStream()));
             PrintWriter clientOut = new PrintWriter(client.getOutputStream(), true)) {

            String targetHost = clientIn.readLine(); // ex: "CHECK 192.168.1.5"
            if (targetHost == null || targetHost.isEmpty()) return;
            // Extraire l'adresse (on ignore le préfixe CHECK)
            String address = targetHost.replaceFirst("(?i)CHECK\\s+", "").trim();

            try (Socket serverSocket = new Socket(address, 1027);
                 BufferedReader serverIn = new BufferedReader(new InputStreamReader(serverSocket.getInputStream()))) {
                serverSocket.setSoTimeout(3000);
                String response = serverIn.readLine();
                clientOut.println(response != null ? response : "Aucune réponse");
            } catch (IOException e) {
                clientOut.println("Hôte injoignable");
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try { client.close(); } catch (IOException ignored) {}
        }
    }
}