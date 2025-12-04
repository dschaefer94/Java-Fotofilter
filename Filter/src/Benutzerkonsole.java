import java.lang.reflect.Method;
import java.util.Scanner;

/**
 * Benutzerkonsole, die als Speed-Dial für die Farbfilter dient.
 */
public class Benutzerkonsole {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Farbfilterprogramm.\n" +
                "Bitte gib den Dateinamen des Bildes ein (z.B. bild.png):");
        Image image = new Image(scanner.nextLine());
        image.laden();
        Method[] methoden = Dial.getFarbfilterMethoden();
        System.out.println("Es gibt folgende Farbfilter:");
        int zähler = 1;
        for (Method methode : methoden) {
            System.out.println(zähler + ". " + Dial.getAnzeigename(methode));
            zähler++;
        }
        System.out.println("Welcher darf es sein? [Zahl eingeben]");
        Dial.farbfilterwahl(methoden[scanner.nextInt() - 1], image);
        scanner.nextLine(); // Puffer leeren von der vorherigen Eingabe, die gerade übergeben wurde
        System.out.println("Wie soll die Bilddatei heißen? [ohne Dateiendung]");
        image.speichern(scanner.nextLine());
        System.out.println("Das Bild wurde gespeichert! :)");
        scanner.close();
    }
}