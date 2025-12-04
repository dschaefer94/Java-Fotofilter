import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Der Dial zum Speed-Dial
 */

public class Dial {

    public static Method[] getFarbfilterMethoden() {
        try {
            Method[] alleMethoden = Class.forName("Filter").getDeclaredMethods();
            //Die durch die veränderte Methode "Comic-Stil (mit Threads)" erzeugte Lambda-Methode
            //nervt, deswegen wird sie hier gefiltert.
            List<Method> filterMethoden = new ArrayList<>();
            for (Method m : alleMethoden) {
                if (!m.getName().startsWith("lambda$")) {
                    filterMethoden.add(m);
                }
            }
            return filterMethoden.toArray(new Method[0]);
        } catch (ClassNotFoundException e) {
            System.err.println("Fehler beim Laden der Farbfilter: :(");
            System.exit(1);
            return new Method[0]; // wird nie erreicht, aber notwendig für den Compiler
        }
    }

    public static String getAnzeigename(Method methode) {
        Anzeigename annotation = methode.getAnnotation(Anzeigename.class);
        if (annotation != null) {
            return annotation.value();
        }
        return methode.getName();
    }

    public static void farbfilterwahl(Method methode, Image bilddatei) {
        try {
            //Zeitmessung
            long startzeit =  System.currentTimeMillis();
            //der erste Übergabewert ist das Objekt, auf dem die Methode aufgerufen wird, hier also null, da die Methode statisch ist
            methode.invoke(null, bilddatei);
            long endzeit =  System.currentTimeMillis();
            System.out.println("Farbfilter " + Dial.getAnzeigename(methode) + " wurde angewendet.");
            System.out.println("Der Vorgang dauerte " + (endzeit - startzeit) + " Millisekunden.");
        } catch (Exception e) {
            System.err.println("Fehler beim Anwenden des Farbfilters: " + e.getMessage());
        }
    }
}




