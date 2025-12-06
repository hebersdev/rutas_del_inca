package rutasDelInca.lugares.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class Lugar {
    
    @JsonProperty("id_lugar")
    private Long id_lugar;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    private String nombre;

    @Size(max = 255, message = "El slug no puede exceder 255 caracteres")
    private String slug;

    private String descripcion;

    @NotEmpty(message = "Debes seleccionar la categoria del lugar")
    private Set<CategoriaLugar> categoriaLugar = new HashSet<>();

    @NotEmpty(message = "Debes seleccionar al menos una actividad")
    private Set<ActividadesLugar> actividadesLugar = new HashSet<>();

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 0, message = "El precio no puede ser negativo")
    private Double precio;

    @NotNull(message = "La duración del tour es obligatorio")
    @Min(value = 1, message = "La duración debe ser al menos 1 hora")
    private Integer duracionTour;

    @NotEmpty(message = "Debe seleccionar al menos un idioma para el tour")
    private Set<IdiomaTour> idiomasTour = new HashSet<>();

    @URL(message = "Debe ser una URL válida")
    private String imagenUrl;

    @NotEmpty(message = "Debe ingresar un detalle")
    @Size(max = 5000, message = "El detalle no puede exceder los 5000 caracteres")
    private String detalle;

    @Size(min = 1, message = "Debes agregar al menos una actividad programada")
    private List<String> actividadesProgramadas = new ArrayList<>();

    private List<String> permitido = new ArrayList<>();
    private List<String> noPermitido = new ArrayList<>();
    private List<String> noAptoPara = new ArrayList<>();
    private List<String> incluye = new ArrayList<>();

    @NotBlank(message = "El link de dirección es obligatorio")
    @URL(message = "Debe ser una URL válida")
    @Size(max = 500, message = "El link de dirección no puede exceder 500 caracteres")
    private String linkDireccion;

    @NotNull
    private boolean controlCupos;

    @NotNull(message = "El stock de adultos es obligatorio")
    @Min(value = 0, message = "El stock de adultos no puede ser negativo")
    private Integer stockAdulto;

    @NotNull(message = "El stock de niños es obligatorio")
    @Min(value = 0, message = "El stock de niños no puede ser negativo")
    private Integer stockNino;

    @JsonIgnore
    private List<Resena> resenas = new ArrayList<>();
    
    @JsonIgnore
    private List<Boleto> boletos = new ArrayList<>();

    public Lugar() {
    }


    public Long getId_lugar() {
        return id_lugar;
    }

    public void setId_lugar(Long id_lugar) {
        this.id_lugar = id_lugar;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }


    public Set<ActividadesLugar> getActividadesLugar() {
        return actividadesLugar;
    }

    public void setActividadesLugar(Set<ActividadesLugar> actividadesLugar) {
        this.actividadesLugar = actividadesLugar;
    }

    public Integer getStockAdulto() {
        return stockAdulto;
    }

    public void setStockAdulto(Integer stockAdulto) {
        this.stockAdulto = stockAdulto;
    }

    public Integer getStockNino() {
        return stockNino;
    }

    public void setStockNino(Integer stockNino) {
        this.stockNino = stockNino;
    }

    public List<Boleto> getBoletos() {
        return boletos;
    }

    public void setBoletos(List<Boleto> boletos) {
        this.boletos = boletos;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Set<CategoriaLugar> getCategoriaLugar() {
        return categoriaLugar;
    }

    public void setCategoriaLugar(Set<CategoriaLugar> categoriaLugar) {
        this.categoriaLugar = categoriaLugar;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public Integer getDuracionTour() {
        return duracionTour;
    }

    public void setDuracionTour(Integer duracionTour) {
        this.duracionTour = duracionTour;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public Set<IdiomaTour> getIdiomasTour() {
        return idiomasTour;
    }

    public void setIdiomasTour(Set<IdiomaTour> idiomasTour) {
        this.idiomasTour = idiomasTour;
    }

    public List<String> getActividadesProgramadas() {
        return actividadesProgramadas;
    }

    public void setActividadesProgramadas(List<String> actividadesProgramadas) {
        this.actividadesProgramadas = actividadesProgramadas;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public List<String> getPermitido() {
        return permitido;
    }

    public void setPermitido(List<String> permitido) {
        this.permitido = permitido;
    }

    public List<String> getNoPermitido() {
        return noPermitido;
    }

    public void setNoPermitido(List<String> noPermitido) {
        this.noPermitido = noPermitido;
    }

    public List<String> getNoAptoPara() {
        return noAptoPara;
    }

    public void setNoAptoPara(List<String> noAptoPara) {
        this.noAptoPara = noAptoPara;
    }

    public List<String> getIncluye() {
        return incluye;
    }

    public void setIncluye(List<String> incluye) {
        this.incluye = incluye;
    }

    public String getLinkDireccion() {
        return linkDireccion;
    }

    public void setLinkDireccion(String linkDireccion) {
        this.linkDireccion = linkDireccion;
    }

    public List<Resena> getResenas() { 
        return resenas; 
    }

    public void setResenas(List<Resena> resenas) { 
        this.resenas = resenas; 
    }

    public boolean isControlCupos() {
        return controlCupos;
    }

    public void setControlCupos(boolean controlCupos) {
        this.controlCupos = controlCupos;
    }
}