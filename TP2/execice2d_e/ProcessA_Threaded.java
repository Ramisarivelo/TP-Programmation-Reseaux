// ProcessA_Threaded.java
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ProcessA_Threaded {
    public static void main(String[] args) throws IOException {
        Socket socket = new Socket("localhost", 1027);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // Thread de réception
        Thread receiver = new Thread(() -> {
            try {
                String msg;
                while ((msg = in.readLine()) != null) {
                    if (msg.equalsIgnoreCase("stop")) {
                        System.out.println("B a demandé l'arrêt.");
                        break;
                    }
                    System.out.println("Reçu de B: " + msg);
                }
            } catch (IOException e) { /* connexion fermée */ }
            finally {
                try { socket.close(); } catch (IOException ignored) {}
            }
        });
        receiver.start();

        // Thread d'envoi (clavier)
        Scanner scanner = new Scanner(System.in);
        String line;
        while (!(line = scanner.nextLine()).equalsIgnoreCase("stop")) {
            out.println(line);
        }
        out.println("stop"); // optionnel, ici c'est B qui décide, mais on peut l'envoyer
        // On laisse B décider, donc on ne ferme pas tout de suite
        try { receiver.join(); } catch (InterruptedException ignored) {}
        scanner.close();
    }
}