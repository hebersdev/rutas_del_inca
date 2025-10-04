package rutasDelInca.lugares.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.HashSet;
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

    @NotBlank(message = "El nombre del guía es obligatorio")
    @Size(min = 5, max = 50, message = "El nombre del guía debe tener entre 5 y 50 caracteres")
    @Column(nullable = false, length = 150)
    private String guia;

    @ElementCollection
    @CollectionTable(
            name = "rutas_del_inca_categorias_lugares",
            joinColumns = @JoinColumn(name = "lugar_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "categoria_lugar", nullable = false)
    @NotEmpty(message = "Debes seleccionar la categoria del lugar")
    private Set<CategoriaLugar> categoriaLugar = new HashSet<>();

    // ✅ NUEVO: Actividades del lugar
    @ElementCollection
    @CollectionTable(
            name = "rutas_del_inca_actividades_lugares",
            joinColumns = @JoinColumn(name = "lugar_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "actividad_lugar", nullable = false)
    @NotEmpty(message = "Debes seleccionar al menos una actividad")
    private Set<ActividadLugar> actividadesLugar = new HashSet<>();

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 0, message = "El precio no puede ser negativo")
    @Column(nullable = false)
    private Double precio;

    @NotNull(message = "La duración del tour es obligatorio")
    @Min(value = 1, message = "La duración debe ser al menos 1 hora")
    @Column(nullable = false)
    private Integer duracionTour;

    @ElementCollection
    @CollectionTable(
            name = "rutas_del_inca_idiomas_tours",
            joinColumns = @JoinColumn(name = "lugar_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "idioma_tour", nullable = false)
    @NotEmpty(message = "Debe seleccionar al menos un idioma para el tour")
    private Set<IdiomaTour> idiomasTour = new HashSet<>();

    @URL(message = "Debe ser una URL válida")
    @Column(length = 500)
    private String imagenUrl;

    // ✅ NUEVAS COLUMNAS DE TEXTO
    @NotBlank(message = "La información importante es obligatoria")
    @Size(max = 1000, message = "La información importante no puede exceder 1000 caracteres")
    @Column(name = "informacion_importante", nullable = false, length = 1000)
    private String informacionImportante;

    @NotBlank(message = "La información de no apto para es obligatoria")
    @Size(max = 500, message = "La información de no apto para no puede exceder 500 caracteres")
    @Column(name = "no_apto_para", nullable = false, length = 500)
    private String noAptoPara;

    @NotBlank(message = "El punto de encuentro es obligatorio")
    @Size(max = 300, message = "El punto de encuentro no puede exceder 300 caracteres")
    @Column(name = "punto_de_encuentro", nullable = false, length = 300)
    private String puntoEncuentro;

    @NotBlank(message = "El link de dirección es obligatorio")
    @URL(message = "Debe ser una URL válida")
    @Size(max = 500, message = "El link de dirección no puede exceder 500 caracteres")
    @Column(name = "link_direccion", nullable = false, length = 500)
    private String linkDireccion;

    public Lugar() {
    }

    // Getters y Setters existentes...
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getGuia() {
        return guia;
    }

    public void setGuia(String guia) {
        this.guia = guia;
    }

    public Set<CategoriaLugar> getCategoriaLugar() {
        return categoriaLugar;
    }

    public void setCategoriaLugar(Set<CategoriaLugar> categoriaLugar) {
        this.categoriaLugar = categoriaLugar;
    }

    // ✅ NUEVO: Getter y Setter para actividades
    public Set<ActividadLugar> getActividadesLugar() {
        return actividadesLugar;
    }

    public void setActividadesLugar(Set<ActividadLugar> actividadesLugar) {
        this.actividadesLugar = actividadesLugar;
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

    public Set<IdiomaTour> getIdiomasTour() {
        return idiomasTour;
    }

    public void setIdiomasTour(Set<IdiomaTour> idiomasTour) {
        this.idiomasTour = idiomasTour;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    // ✅ NUEVOS: Getters y Setters para las nuevas columnas
    public String getInformacionImportante() {
        return informacionImportante;
    }

    public void setInformacionImportante(String informacionImportante) {
        this.informacionImportante = informacionImportante;
    }

    public String getNoAptoPara() {
        return noAptoPara;
    }

    public void setNoAptoPara(String noAptoPara) {
        this.noAptoPara = noAptoPara;
    }

    public String getPuntoEncuentro() {
        return puntoEncuentro;
    }

    public void setPuntoEncuentro(String puntoEncuentro) {
        this.puntoEncuentro = puntoEncuentro;
    }

    public String getLinkDireccion() {
        return linkDireccion;
    }

    public void setLinkDireccion(String linkDireccion) {
        this.linkDireccion = linkDireccion;
    }
}