// PeriodicServer.java
import java.io.*;
import java.net.*;
import java.time.LocalTime;
import java.util.concurrent.*;

public class PeriodicServer {
    private static final ExecutorService pool = Executors.newCachedThreadPool();

    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(1027);
        System.out.println("Serveur périodique sur le port 1027");
        while (true) {
            Socket client = server.accept();
            pool.execute(new ClientTask(client));
        }
    }

    static class ClientTask implements Runnable {
        private Socket socket;
        public ClientTask(Socket socket) { this.socket = socket; }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
                String firstRequest = in.readLine(); // première requête
                System.out.println("Première requête reçue, début de l'envoi périodique");
                ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
                scheduler.scheduleAtFixedRate(() -> {
                    try {
                        out.println("Message périodique : " + LocalTime.now());
                    } catch (Exception e) {
                        scheduler.shutdown();
                    }
                }, 0, 5, TimeUnit.SECONDS);

                // Attendre que le client ferme la connexion
                while (in.readLine() != null) { /* garder la connexion */ }
                scheduler.shutdown();
            } catch (IOException e) {
                // client déconnecté
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
            }
        }
    }
}