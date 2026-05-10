// ProcessB.java
import java.io.*;
import java.net.*;

public class ProcessB {
    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(1027);
             Socket client = server.accept();
             BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.equalsIgnoreCase("stop")) break;
                System.out.println(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}