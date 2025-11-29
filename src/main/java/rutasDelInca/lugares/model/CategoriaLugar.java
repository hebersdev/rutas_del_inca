package rutasDelInca.lugares.model;

import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.STRING)
public enum CategoriaLugar {
    DEPORTE,
    CULTURAL,
    NATURALEZA,
    AVENTURA,
    GASTRONOMIA,
}
