package rutasDelInca.lugares.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Boletos")
public class Boleto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_Boleto")
    private Long id_Boleto;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_lugar")
    private Lugar lugar;

    @Column(name = "nombre_lugar", nullable = true, length = 255)
    private String nombreLugar;

    @Enumerated(EnumType.STRING)
    @Column(name = "idioma_tour", nullable = false, length = 50)
    private IdiomaTour idiomaTour;

    @Column(name = "cantidad_adultos", nullable = false)
    private int cantidadAdultos;

    @Column(name = "cantidad_ninos", nullable = false)
    private int cantidadNinos;

    @Column(name = "fecha_Boleto", nullable = false)
    private LocalDate fechaBoleto;

    @Column(nullable = false)
    private double total;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_pago", nullable = false, length = 20)
    private EstadoPago estadoPago;

    @Column(name = "fecha_pago")
    private LocalDateTime fechaPago;

    @Column(name = "codigo_transaccion", length = 500)
    private String codigoTransaccion;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_boleto", nullable = false)
    private EstadoBoleto estadoBoleto = EstadoBoleto.DISPONIBLE; // Valor por defecto

    @Column(name = "fecha_uso")
    private LocalDate fechaUso; // Fecha cuando se escaneó (sin hora)

    public Boleto() {
    }

    public Long getId_Boleto() {
        return id_Boleto;
    }

    public void setId_Boleto(Long id_Boleto) {
        this.id_Boleto = id_Boleto;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Lugar getLugar() {
        return lugar;
    }

    public void setLugar(Lugar lugar) {
        this.lugar = lugar;
    }

    public String getNombreLugar() {
        return nombreLugar;
    }

    public void setNombreLugar(String nombreLugar) {
        this.nombreLugar = nombreLugar;
    }

    public IdiomaTour getIdiomaTour() {
        return idiomaTour;
    }

    public void setIdiomaTour(IdiomaTour idiomaTour) {
        this.idiomaTour = idiomaTour;
    }

    public int getCantidadAdultos() {
        return cantidadAdultos;
    }

    public void setCantidadAdultos(int cantidadAdultos) {
        this.cantidadAdultos = cantidadAdultos;
    }

    public int getCantidadNinos() {
        return cantidadNinos;
    }

    public void setCantidadNinos(int cantidadNinos) {
        this.cantidadNinos = cantidadNinos;
    }

    public LocalDate getFechaBoleto() {
        return fechaBoleto;
    }

    public void setFechaBoleto(LocalDate fechaBoleto) {
        this.fechaBoleto = fechaBoleto;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public EstadoPago getEstadoPago() {
        return estadoPago;
    }

    public void setEstadoPago(EstadoPago estadoPago) {
        this.estadoPago = estadoPago;
    }

    public String getCodigoTransaccion() {
        return codigoTransaccion;
    }

    public void setCodigoTransaccion(String codigoTransaccion) {
        this.codigoTransaccion = codigoTransaccion;
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDateTime fechaPago) {
        this.fechaPago = fechaPago;
    }

    public EstadoBoleto getEstadoBoleto() {
        return estadoBoleto;
    }

    public void setEstadoBoleto(EstadoBoleto estadoBoleto) {
        this.estadoBoleto = estadoBoleto;
    }

    public LocalDate getFechaUso() {
        return fechaUso;
    }

    public void setFechaUso(LocalDate fechaUso) {
        this.fechaUso = fechaUso;
    }
}