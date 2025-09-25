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

    @ElementCollection(targetClass = CategoriaLugar.class)
    @CollectionTable(
            name = "rutasDelInca_categorias_lugares",
            joinColumns = @JoinColumn(name = "categoria_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "categoria_lugar")
    @NotEmpty(message = "Debes seleccionar la categoria del lugar")
    private Set<CategoriaLugar> categoriaLugar = new HashSet<>();


    @ElementCollection(targetClass = NivelLugar.class)
    @CollectionTable(
            name = "rutasDelInca_niveles_lugares",
            joinColumns = @JoinColumn(name = "lugar_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_lugar")
    @NotEmpty(message = "Debe seleccionar el nivel del lugar")
    private Set<NivelLugar> nivelLugar = new HashSet<>();

    @Min(value = 0, message = "El descuento no puede ser negativo")
    @Column
    private double descuento;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 0, message = "El precio no puede ser negativo")
    @Column(nullable = false)
    private Double precio;

    @NotNull(message = "La duración del tour es obligatorio")
    @Min(value = 1, message = "La duración debe ser al menos 1 hora")
    @Column(nullable = false)
    private Integer duracionTour;

    @ElementCollection(targetClass = IdiomaTour.class)
    @CollectionTable(
            name = "rutasDelInca_idiomas_tours",
            joinColumns = @JoinColumn(name = "lugar_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "idioma_tour")
    @NotEmpty(message = "Debe seleccionar al menos un idioma para el tour")
    private Set<IdiomaTour> idiomasTour = new HashSet<>();

    @URL(message = "Debe ser una URL válida")
    @Column(length = 500)
    private String imagenUrl;

    public Lugar(){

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

    public Set<NivelLugar> getNivelLugar() {
        return nivelLugar;
    }

    public void setNivelLugar(Set<NivelLugar> nivelLugar) {
        this.nivelLugar = nivelLugar;
    }

    public double getDescuento() {
        return descuento;
    }

    public void setDescuento(double descuento) {
        this.descuento = descuento;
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
}
