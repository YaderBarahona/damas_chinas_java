package red;

import java.io.Serializable;
import java.util.Date;

/**
 * Clase que representa los mensajes intercambiados entre cliente y servidor
 */
public class Mensaje implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private TipoMensaje tipo;
    private String contenido;
    private Object datos;
    private Date timestamp;
    
    public Mensaje(TipoMensaje tipo, String contenido) {
        this.tipo = tipo;
        this.contenido = contenido;
        this.timestamp = new Date();
    }
    
    public Mensaje(TipoMensaje tipo, String contenido, Object datos) {
        this(tipo, contenido);
        this.datos = datos;
    }
    
    // Getters y Setters
    public TipoMensaje getTipo() { return tipo; }
    public void setTipo(TipoMensaje tipo) { this.tipo = tipo; }
    
    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }
    
    public Object getDatos() { return datos; }
    public void setDatos(Object datos) { this.datos = datos; }
    
    public Date getTimestamp() { return timestamp; }
    
    @Override
    public String toString() {
        return String.format("[%s] %s: %s", timestamp, tipo, contenido);
    }
}
