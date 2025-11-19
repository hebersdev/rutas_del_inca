package rutasDelInca.lugares.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "lugares")
public class Lugar {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_lugar;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    @Column(unique = true, nullable = false, length = 100)
    private String nombre;

    @Column(length = 2000)
    private String descripcion;

    @ElementCollection
    @CollectionTable(name = "rutas_del_inca_categorias_lugares", joinColumns = @JoinColumn(name = "lugar_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "categoria_lugar", nullable = false)
    @NotEmpty(message = "Debes seleccionar la categoria del lugar")
    private Set<CategoriaLugar> categoriaLugar = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "rutas_del_inca_actividades_lugares", joinColumns = @JoinColumn(name = "lugar_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "actividad_lugar", nullable = false)
    @NotEmpty(message = "Debes seleccionar al menos una actividad")
    private Set<ActividadesLugar> actividadesLugar = new HashSet<>();

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 0, message = "El precio no puede ser negativo")
    @Column(nullable = false)
    private Double precio;

    @NotNull(message = "La duración del tour es obligatorio")
    @Min(value = 1, message = "La duración debe ser al menos 1 hora")
    @Column(name = "duracion_tour", nullable = false)
    private Integer duracionTour;

    @ElementCollection
    @CollectionTable(name = "rutas_del_inca_idiomas_tours", joinColumns = @JoinColumn(name = "lugar_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "idioma_tour", nullable = false)
    @NotEmpty(message = "Debe seleccionar al menos un idioma para el tour")
    private Set<IdiomaTour> idiomasTour = new HashSet<>();

    @URL(message = "Debe ser una URL válida")
    @Column(length = 500)
    private String imagenUrl;

    @Column(name = "detalle", nullable = false, length = 5000)
    @NotEmpty(message = "Debe ingresar un detalle")
    @Size(max = 5000, message = "El detalle no puede exceder los 5000 caracteres")
    private String detalle;

    @ElementCollection
    @CollectionTable(name = "rutas_del_inca_actividades_programadas", joinColumns = @JoinColumn(name = "lugar_id"))
    @Column(name = "actividad", nullable = false, length = 500)
    @Size(min = 1, message = "Debes agregar al menos una actividad programada")
    private List<String> actividadesProgramadas = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "rutas_del_inca_permitido", joinColumns = @JoinColumn(name = "lugar_id"))
    @Column(name = "item", nullable = false, length = 1000)
    private List<String> permitido = new ArrayList<>();
    @ElementCollection
    @CollectionTable(name = "rutas_del_inca_no_permitido", joinColumns = @JoinColumn(name = "lugar_id"))
    @Column(name = "item", nullable = false, length = 300)
    private List<String> noPermitido = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "rutas_del_inca_no_apto_para", joinColumns = @JoinColumn(name = "lugar_id"))
    @Column(name = "restriccion", nullable = false, length = 500)
    private List<String> noAptoPara = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "rutas_del_inca_incluye_lugar", joinColumns = @JoinColumn(name = "lugar_id"))
    @Column(name = "detalle", nullable = false)
    private List<String> incluye = new ArrayList<>();

    @NotBlank(message = "El link de dirección es obligatorio")
    @URL(message = "Debe ser una URL válida")
    @Size(max = 500, message = "El link de dirección no puede exceder 500 caracteres")
    @Column(name = "link_direccion", nullable = false, length = 500)
    private String linkDireccion;

    @NotNull
    @Column(name = "control_cupos", nullable = false)
    private boolean controlCupos;

    @NotNull(message = "El stock de adultos es obligatorio")
    @Min(value = 0, message = "El stock de adultos no puede ser negativo")
    @Column(name = "stock_adulto", nullable = false)
    private Integer stockAdulto;

    @NotNull(message = "El stock de niños es obligatorio")
    @Min(value = 0, message = "El stock de niños no puede ser negativo")
    @Column(name = "stock_nino", nullable = false)
    private Integer stockNino;

    @OneToMany(mappedBy = "lugar", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Resena> resenas = new ArrayList<>();

    @OneToMany(mappedBy = "lugar", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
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
    public List<Resena> getResenas() { return resenas; }
    public void setResenas(List<Resena> resenas) { this.resenas = resenas; }

    public boolean isControlCupos() {
        return controlCupos;
    }

    public void setControlCupos(boolean controlCupos) {
        this.controlCupos = controlCupos;
    }
}