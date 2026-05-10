// ProcessB_Threaded.java
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ProcessB_Threaded {
    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(1027);
        Socket socket = server.accept();
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // Thread de réception
        Thread receiver = new Thread(() -> {
            try {
                String msg;
                while ((msg = in.readLine()) != null) {
                    if (msg.equalsIgnoreCase("stop")) {
                        System.out.println("A a demandé l'arrêt.");
                        break;
                    }
                    System.out.println("Reçu de A: " + msg);
                }
            } catch (IOException e) { /* connexion fermée */ }
            finally {
                try { socket.close(); } catch (IOException ignored) {}
            }
        });
        receiver.start();

        // Thread d'envoi (clavier) – c'est ici qu'on lit "stop"
        Scanner scanner = new Scanner(System.in);
        String line;
        while (!(line = scanner.nextLine()).equalsIgnoreCase("stop")) {
            out.println(line);
        }
        out.println("stop"); // signal pour A
        scanner.close();
        try { receiver.join(); } catch (InterruptedException ignored) {}
        server.close();
    }
}