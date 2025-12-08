package rutasDelInca.lugares.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.STRING)
public enum IdiomaTour {
    ESPANOL("Español"),
    INGLES("Inglés"),
    FRANCES("Francés"),
    JAPONES("Japonés"),
    PORTUGUES("Portugués");

    private final String displayName;

    IdiomaTour(String displayName) {
        this.displayName = displayName;
    }

    @com.fasterxml.jackson.annotation.JsonValue
    public String getDisplayName() {
        return displayName;
    }

    @com.fasterxml.jackson.annotation.JsonCreator
    public static IdiomaTour fromString(String text) {
        for (IdiomaTour b : IdiomaTour.values()) {
            if (b.displayName.equalsIgnoreCase(text) || b.name().equalsIgnoreCase(text)) {
                return b;
            }
        }
        // Fallback for legacy "ESPAÑOL" with N
        if ("ESPAÑOL".equalsIgnoreCase(text)) {
            return ESPANOL;
        }
        throw new IllegalArgumentException("Idioma no válido: " + text);
    }
}
