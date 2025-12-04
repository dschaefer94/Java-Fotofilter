import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Image {
    private final String dateiname;
    private BufferedImage bild;

    public Image(String dateiname) {
        this.dateiname = dateiname;
    }

    //für die Filter-Klassen, um auf das Bild zugreifen zu können
    //BufferedImage, da setRGB() und getRGB() nur auf BufferedImage funktioniert
    public BufferedImage getBild() {
        return bild;
    }

    public void laden() {
        try {
            bild = ImageIO.read(new File(dateiname));
        } catch (Exception e) {
            System.err.println("Fehler beim Laden des Bildes :(");
            System.exit(1);
        }
    }

    public void speichern(String zielDateiname) {
        try {
            // Zielordner erstellen, falls er nicht existiert
            File ordner = new File("gefiltert");
            if (!ordner.exists()) {
                ordner.mkdirs();
            }
            // Dateiendung des Bildes ermitteln, damit das Bild im richtigen Format gespeichert wird
            //+1, da der Punkt zum Format-Parameter nicht rein darf
            String endung = dateiname.substring(dateiname.lastIndexOf('.') + 1);
            //neuer Name und auch den Dateitypen des Bildes übernehmen
            ImageIO.write(bild, endung, new File(ordner, zielDateiname + "." + endung));
            System.out.println(dateiname.substring(dateiname.lastIndexOf('.') + 1));
        } catch (IOException e) {
            //Fehlerbehandlung Variante 2: System.exit(1) mit Fehlermeldung. 1 bedeutet Programmabbruch durch Fehler
            System.err.println("Fehler beim Speichern des Bildes :(");
            System.exit(1);
        }
    }
}
