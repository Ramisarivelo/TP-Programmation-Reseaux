// ProxyClient.java
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ProxyClient {
    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Entrez l'adresse de la machine cible : ");
        String target = scanner.nextLine();
        scanner.close();

        try (Socket proxy = new Socket("localhost", 1026);
             PrintWriter out = new PrintWriter(proxy.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(proxy.getInputStream()))) {
            out.println("CHECK " + target);
            String response = in.readLine();
            System.out.println("Réponse du serveur distant via proxy : " + response);
        }
    }
}