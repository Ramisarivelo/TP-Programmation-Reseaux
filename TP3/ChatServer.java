// ChatServer.java
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ChatServer {
    private static final List<PrintWriter> clients = new CopyOnWriteArrayList<>();

    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(1027);
        System.out.println("Serveur démarré sur le port 1027");
        while (true) {
            Socket clientSocket = server.accept();
            new Thread(new ClientHandler(clientSocket)).start();
        }
    }

    static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                clients.add(out);

                String message;
                while ((message = in.readLine()) != null) {
                    System.out.println("Reçu : " + message);
                    // Broadcast à tous les clients
                    for (PrintWriter writer : clients) {
                        writer.println(message);
                    }
                }
            } catch (IOException e) {
                System.out.println("Client déconnecté");
            } finally {
                if (out != null) clients.remove(out);
                try { socket.close(); } catch (IOException ignored) {}
            }
        }
    }
}