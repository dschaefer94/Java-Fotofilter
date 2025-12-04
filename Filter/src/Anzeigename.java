import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
/* Annotationsklasse, die den Anzeigenamen eines Farbfilters angibt.
 * Wird verwendet, um die Custom-Namen der Methoden in der Benutzerkonsole anzuzeigen anstatt die Methodennamen selbst
 */
public @interface Anzeigename {
    String value();
}
