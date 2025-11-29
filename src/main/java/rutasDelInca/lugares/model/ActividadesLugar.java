package rutasDelInca.lugares.model;

import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.STRING)
public enum ActividadesLugar {
    TALLER,
    TOUR_GUIADO,
    EXCURSION,
    ACTIVIDAD_ACUATICA,
    TICKET_ENTRADA
}
