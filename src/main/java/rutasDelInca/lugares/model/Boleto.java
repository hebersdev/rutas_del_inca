package rutasDelInca.lugares.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Boleto {

    @JsonProperty("id_Boleto")
    private Long id_Boleto;
    
    @JsonProperty("id_usuario")
    private Long id_usuario;
    
    @JsonProperty("id_lugar")
    private Long id_lugar;
    private String nombreLugar;
    private IdiomaTour idiomaTour;
    private int cantidadAdultos;
    private int cantidadNinos;
    private LocalDate fechaBoleto;
    private double total;
    private EstadoPago estadoPago;
    private LocalDateTime fechaPago;
    private String codigoTransaccion;
    private EstadoBoleto estadoBoleto = EstadoBoleto.DISPONIBLE;
    private LocalDate fechaUso;
    private Usuario usuario;
    private Lugar lugar;

    public Boleto() {
    }

    public Long getId_Boleto() {
        return id_Boleto;
    }

    public void setId_Boleto(Long id_Boleto) {
        this.id_Boleto = id_Boleto;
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

    @Override
    public String toString() {
        return "Boleto{" +
                "id_Boleto=" + id_Boleto +
                ", id_usuario=" + id_usuario +
                ", id_lugar=" + id_lugar +
                ", nombreLugar='" + nombreLugar + '\'' +
                ", idiomaTour=" + idiomaTour +
                ", cantidadAdultos=" + cantidadAdultos +
                ", cantidadNinos=" + cantidadNinos +
                ", fechaBoleto=" + fechaBoleto +
                ", total=" + total +
                ", estadoPago=" + estadoPago +
                ", fechaPago=" + fechaPago +
                ", codigoTransaccion='" + codigoTransaccion + '\'' +
                ", estadoBoleto=" + estadoBoleto +
                ", fechaUso=" + fechaUso +
                '}';
    }
}