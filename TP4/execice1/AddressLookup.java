// AddressLookup.java
import java.net.*;
import java.util.Scanner;

public class AddressLookup {
    public static void main(String[] args) throws UnknownHostException {
        System.out.println("Adresse locale : " + InetAddress.getLocalHost().getHostAddress());
        Scanner scanner = new Scanner(System.in);
        String input;
        System.out.println("Entrez un nom d'hôte (\"stop\" pour quitter) :");
        while (!(input = scanner.nextLine()).equalsIgnoreCase("stop")) {
            try {
                InetAddress addr = InetAddress.getByName(input);
                System.out.println("Adresse IP : " + addr.getHostAddress());
            } catch (UnknownHostException e) {
                System.out.println("Hôte inconnu.");
            }
        }
        scanner.close();
    }
}