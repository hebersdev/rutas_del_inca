package rutasDelInca.lugares.model;

import java.time.LocalDateTime;

/**
 * POJO que representa una Reseña sin anotaciones JPA
 * Para usar con JdbcTemplate
 */
public class Resena {

    private Long idResena;
    
    // Foreign Keys
    private Long id_usuario;
    private Long id_lugar;
    private Long id_boleto;
    
    private Integer calificacionGeneral;
    private Integer atencion;
    private Integer experiencia;
    private Integer recomendacion;
    private String comentario;
    private LocalDateTime fechaCreacion;
    
    // Objetos relacionados (cargados manualmente por DAOs)
    private Usuario usuario;
    private Lugar lugar;
    private Boleto boleto;

    public Resena() {}

    // Getters y Setters

    public Long getIdResena() {
        return idResena;
    }

    public void setIdResena(Long idResena) {
        this.idResena = idResena;
    }

    public Long getIdUsuario() {
        return id_usuario;
    }

    public void setIdUsuario(Long id_usuario) {
        this.id_usuario = id_usuario;
    }

    public Long getIdLugar() {
        return id_lugar;
    }

    public void setIdLugar(Long id_lugar) {
        this.id_lugar = id_lugar;
    }

    public Long getIdBoleto() {
        return id_boleto;
    }

    public void setIdBoleto(Long id_boleto) {
        this.id_boleto = id_boleto;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
        if (usuario != null) {
            this.id_usuario = usuario.getIdUsuario();
        }
    }

    public Lugar getLugar() {
        return lugar;
    }

    public void setLugar(Lugar lugar) {
        this.lugar = lugar;
        if (lugar != null) {
            this.id_lugar = lugar.getId_lugar();
        }
    }

    public Boleto getBoleto() {
        return boleto;
    }

    public void setBoleto(Boleto boleto) {
        this.boleto = boleto;
        if (boleto != null) {
            this.id_boleto = boleto.getId_Boleto();
        }
   

}

    public Integer getCalificacionGeneral() {
        return calificacionGeneral;
    }

    public void setCalificacionGeneral(Integer calificacionGeneral) {
        this.calificacionGeneral = calificacionGeneral;
    }

    public Integer getAtencion() {
        return atencion;
    }

    public void setAtencion(Integer atencion) {
        this.atencion = atencion;
    }

    public Integer getExperiencia() {
        return experiencia;
    }

    public void setExperiencia(Integer experiencia) {
        this.experiencia = experiencia;
    }

    public Integer getRecomendacion() {
        return recomendacion;
    }

    public void setRecomendacion(Integer recomendacion) {
        this.recomendacion = recomendacion;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}
