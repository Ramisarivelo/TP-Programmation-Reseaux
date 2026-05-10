// ActiveClient.java
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ActiveClient {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Adresse de la machine à tester : ");
        String host = scanner.nextLine();
        scanner.close();

        try (Socket socket = new Socket(host, 1027);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String response = in.readLine();
            System.out.println("Réponse : " + response);
        } catch (IOException e) {
            System.out.println("Machine inactive ou injoignable.");
        }
    }
}