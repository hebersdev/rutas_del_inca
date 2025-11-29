package rutasDelInca.lugares.model;

import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.STRING)
public enum IdiomaTour {
    ESPAÑOL,
    INGLES,
    FRANCES,
    JAPONES,
    PORTUGUES
}
