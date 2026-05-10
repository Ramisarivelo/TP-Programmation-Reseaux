// UdpClient.java
import java.net.*;
import java.util.Scanner;

public class UdpClient {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket();
        InetAddress serverAddress = InetAddress.getByName("localhost");
        Scanner scanner = new Scanner(System.in);

        String line;
        System.out.println("Entrez un message (\"stop\" pour quitter) :");
        while (!(line = scanner.nextLine()).equalsIgnoreCase("stop")) {
            byte[] data = line.getBytes();
            DatagramPacket packet = new DatagramPacket(data, data.length, serverAddress, 9876);
            socket.send(packet);
        }
        socket.close();
        scanner.close();
    }
}