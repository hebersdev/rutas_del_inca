package rutasDelInca.lugares.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.STRING)
public enum IdiomaTour {
    @JsonAlias("ESPAÑOL")
    ESPANOL,
    INGLES,
    FRANCES,
    JAPONES,
    PORTUGUES
}
