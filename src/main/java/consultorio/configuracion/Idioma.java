package consultorio.configuracion;

import java.util.Locale;
import java.util.ResourceBundle;

public class Idioma {
    private Locale locale;
    private ResourceBundle bundle;
    private static Idioma instancia;

    private Idioma() {
        Locale sistema = Locale.getDefault();
        if (sistema.getLanguage().equals("en")) {
            locale = Locale.of("en");
        } else {
            locale = Locale.of("es");
        }
        bundle = ResourceBundle.getBundle("messages", locale);
    }

    public static Idioma getInstance() {
        if (instancia == null) {
            instancia = new Idioma();
        }
        return instancia;
    }

    public ResourceBundle getBundle() {
        return bundle;
    }

    public String get(String clave) {
        return bundle.getString(clave);
    }

    public Locale getLocale() {
        return locale;
    }
}
