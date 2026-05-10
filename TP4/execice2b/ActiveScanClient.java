// ActiveScanClient.java
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ActiveScanClient {
    public static void main(String[] args) throws UnknownHostException {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Adresse IP de base (ex: 192.168.1.1) : ");
        String baseIP = scanner.nextLine();
        scanner.close();

        // Extraire le préfixe et le dernier octet
        int lastDot = baseIP.lastIndexOf('.');
        if (lastDot == -1) {
            System.out.println("Adresse invalide");
            return;
        }
        String prefix = baseIP.substring(0, lastDot + 1);
        int startIP = Integer.parseInt(baseIP.substring(lastDot + 1));

        for (int i = 0; i < 25; i++) {
            String ip = prefix + (startIP + i);
            try (Socket socket = new Socket(ip, 1027);
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                socket.setSoTimeout(2000); // timeout de 2 secondes
                String response = in.readLine();
                System.out.println(ip + " : ACTIF (" + response + ")");
            } catch (IOException e) {
                System.out.println(ip + " : inactif");
            }
        }
    }
}