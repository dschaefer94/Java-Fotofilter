import java.awt.image.BufferedImage;
import java.util.Scanner;

public class Filter {
    @Anzeigename("Rotstich")
    public static void rotMax(Image bilddatei) {
        BufferedImage bild = bilddatei.getBild();
        for (int y = 0; y < bild.getHeight(); y++) {
            for (int x = 0; x < bild.getWidth(); x++) {
                int rgba = bild.getRGB(x, y);
                // Setze den Rotwert auf 255 und lasse die anderen Farben unverändert
                // 0x bedeutet, dass es sich um eine Hexadezimalzahl handelt
                // & bedeutet, dass eine Bit-Maske angewendet wird, um nur bestimmte Bits zu behalten
                // 0xff00ffff bedeutet: Alpha bleibt, rot wird auf 0 gesetzt, grün und blau bleiben auch
                // das "|" ist hier ein Bit-Operator, der die Bits der Farben kombiniert
                //0xff bedeutet im Hexadezimal 255. Diese werden 16 Stellen nach links geschoben, um sie auf die Position von Rot zu bringen
                int newRGBA = (rgba & 0xff00ffff) | (0xff << 16);
                bild.setRGB(x, y, newRGBA);
            }
        }
    }

    @Anzeigename("Schwarz-Weiß")
    public static void schwarzWeiß(Image bilddatei) {
        BufferedImage bild = bilddatei.getBild();
        for (int y = 0; y < bild.getHeight(); y++) {
            for (int x = 0; x < bild.getWidth(); x++) {
                int rgba = bild.getRGB(x, y);
                // Extrahiere die Farbkomponenten separat
                // 0xff bewirkt, nur die unteren 8 Bits zu behalten, die wir ja vorher geshiftet haben (Maske wie oben)
                int alpha = rgba >> 24;
                int red = (rgba >> 16) & 0xff;
                int green = (rgba >> 8) & 0xff;
                int blue = rgba & 0xff;
                // Berechne den Grauwert nach Helligkeitsempfinden (Formel von Folie übernommen)
                int grey = (int) (0.2126 * red + 0.7152 * green + 0.0722 * blue);

                int newRGBA = (alpha << 24) | (grey << 16) | (grey << 8) | grey;
                bild.setRGB(x, y, newRGBA);
            }
        }
    }

    @Anzeigename("Comic-Stil (mit Threads)")
    public static void comicStil(Image bilddatei) {
        BufferedImage bild = bilddatei.getBild();
        int threads = Runtime.getRuntime().availableProcessors();
        System.out.println("Anzahl der verfügbaren Threads: " + threads +". Wir nutzen aber nur 4.");
        // Anzahl der verfügbaren Prozessoren wird ermittelt, um die Threads zu erstellen
        Thread[] worker = new Thread[2];
        int height = bild.getHeight();
        int blockSize = height / 2;

        for (int t = 0; t < 2; t++) {
            final int startY = t * blockSize;
            // Berechnung des End-Y-Wertes für den letzten Thread, um die Höhe des Bildes nicht zu überschreiten
            final int endY = (t == 2 - 1) ? height : (t + 1) * blockSize;
            worker[t] = new Thread(() -> {
        for (int y = startY; y < endY; y++) {
            for (int x = 0; x < bild.getWidth(); x++) {
                int rgba = bild.getRGB(x, y);
                int alpha = (rgba >> 24) & 0xff;
                int red = (rgba >> 16) & 0xff;
                int green = (rgba >> 8) & 0xff;
                int blue = rgba & 0xff;

                // Farben auf 4 Stufen reduzieren (posterize): zuerst auf 0-3 und dann also auf 0, 64, 128, 192
                red = (red / 64) * 64;
                green = (green / 64) * 64;
                blue = (blue / 64) * 64;

                // Sättigung erhöhen
                //java.awt.Color.RGBtoHSB konvertiert RGB zu HSB (Hue, Saturation, Brightness). HSB bedeutet Farbton, Sättigung und Helligkeit
                // die vier Parameter sind: Rot, Grün, Blau und ein Array für die HSB-Werte (hier null, da wir es nicht brauchen)
                float[] hsb = java.awt.Color.RGBtoHSB(red, green, blue, null);
                hsb[1] = Math.min(1.0f, hsb[1] * 1.5f); // Sättigung verstärken (hsb[1] ist die Sättigung)
                hsb[2] = Math.min(1.0f, hsb[2] * 1.1f); // Helligkeit leicht erhöhen (hsb[2] ist die Helligkeit)
                int rgb = java.awt.Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
                // zurück mit den neuen Werten und dem Alpha, der noch von Anfang an oben herumliegt
                int newRGBA = (alpha << 24) | (rgb & 0x00ffffff);
                bild.setRGB(x, y, newRGBA);
            }
        }
    });
            // Starte den Thread, der die Bildverarbeitung übernimmt
            worker[t].start();
        }
        // Warte, bis alle Threads fertig sind
        for (Thread t : worker) {
            try {
                t.join();
            }
            catch (InterruptedException e) {
                System.err.println("Threads klappte nicht :(");;
            }
        }
    }
    @Anzeigename("Comic-Stil (ohne Threads)")
    public static void comicStilOhneThreads(Image bilddatei) {
        BufferedImage bild = bilddatei.getBild();
        for (int y = 0; y < bild.getHeight(); y++) {
            for (int x = 0; x < bild.getWidth(); x++) {
                int rgba = bild.getRGB(x, y);
                int alpha = (rgba >> 24) & 0xff;
                int red = (rgba >> 16) & 0xff;
                int green = (rgba >> 8) & 0xff;
                int blue = rgba & 0xff;

                red = (red / 64) * 64;
                green = (green / 64) * 64;
                blue = (blue / 64) * 64;

                float[] hsb = java.awt.Color.RGBtoHSB(red, green, blue, null);
                hsb[1] = Math.min(1.0f, hsb[1] * 1.5f);
                hsb[2] = Math.min(1.0f, hsb[2] * 1.1f);
                int rgb = java.awt.Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
                int newRGBA = (alpha << 24) | (rgb & 0x00ffffff);
                bild.setRGB(x, y, newRGBA);
            }
        }
    }

    @Anzeigename("Verpixelt")
    public static void verpixelt(Image bilddatei) {
        Scanner scanner = new Scanner(System.in);
        BufferedImage bild = bilddatei.getBild();
        System.out.println("Wie groß sollen die Pixelblöcke sein?");
        int pixelSize = scanner.nextInt(); // Größe der Pixelblöcke
        for (int y = 0; y < bild.getHeight(); y += pixelSize) {
            for (int x = 0; x < bild.getWidth(); x += pixelSize) {
                int rgba = bild.getRGB(x, y);
                // Setze alle Pixel im Block auf die Farbe des ersten Pixels
                // die Und-Verknüpfung in der Schleife sorgt dafür, dass die Schleife nicht über das Bild hinausgeht
                for (int dy = 0; dy < pixelSize && (y + dy) < bild.getHeight(); dy++) {
                    for (int dx = 0; dx < pixelSize && (x + dx) < bild.getWidth(); dx++) {
                        // Setze die Pixel (x+dx, y+dy) auf die Farbe des ersten Pixels (x, y)
                        bild.setRGB(x + dx, y + dy, rgba);
                    }
                }
            }
        }
    }
}


