// ReadUntilStop.java
import java.util.Scanner;

public class ReadUntilStop {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line;
        System.out.println("Tapez des chaines (\"stop\" pour arreter) :");
        while (!(line = scanner.nextLine()).equalsIgnoreCase("stop")) {
            System.out.println(line);
        }
        System.out.println("Arrêt.");
        scanner.close();
    }
}