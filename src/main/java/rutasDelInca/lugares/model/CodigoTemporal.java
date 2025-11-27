package rutasDelInca.lugares.model;

import java.time.LocalDateTime;

/**
 * POJO que representa un Código Temporal sin anotaciones JPA
 * Para usar con JdbcTemplate
 */
public class CodigoTemporal {

    private Long id;
    private String email;
    private String codigo;
    private LocalDateTime expiracion;
    private boolean usado = false;
    private int intentos = 0;

    public CodigoTemporal() {}

    public CodigoTemporal(String email, String codigo, LocalDateTime expiracion) {
        this.email = email;
        this.codigo = codigo;
        this.expiracion = expiracion;
    }

    // Getters y Setters

    public Long getId() { 
        return id; 
    }
    
    public void setId(Long id) { 
        this.id = id; 
    }

    public String getEmail() { 
        return email; 
    }
    
    public void setEmail(String email) { 
        this.email = email; 
    }

    public String getCodigo() { 
        return codigo; 
    }
    
    public void setCodigo(String codigo) { 
        this.codigo = codigo; 
    }

    public LocalDateTime getExpiracion() { 
        return expiracion; 
    }
    
    public void setExpiracion(LocalDateTime expiracion) { 
        this.expiracion = expiracion; 
    }

    public boolean isUsado() { 
        return usado; 
    }
    
    public void setUsado(boolean usado) { 
        this.usado = usado; 
    }

    public int getIntentos() { 
        return intentos; 
    }
    
    public void setIntentos(int intentos) { 
        this.intentos = intentos; 
    }
}