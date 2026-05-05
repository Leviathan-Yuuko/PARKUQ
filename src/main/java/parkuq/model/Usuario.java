package parkuq.model;

import parkuq.model.enums.TipoUsuario;

public class Usuario {

    private String      nombre;
    private String      identificacion;
    private TipoUsuario tipoUsuario;
    private double      descuento; // valor entre 0.0 y 1.0

    // ── Constructor ─────────────────────────────────────────
    public Usuario(String nombre, String identificacion,
                   TipoUsuario tipoUsuario, double descuento) {
        this.nombre         = nombre;
        this.identificacion = identificacion;
        this.tipoUsuario    = tipoUsuario;
        setDescuento(descuento); // usa el setter con validación
    }

    // ── Método de utilidad ──────────────────────────────────
    public boolean tieneDescuento() {
        return this.descuento > 0.0;
    }

    // ── Getters ─────────────────────────────────────────────
    public String getNombre() {
        return nombre;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public TipoUsuario getTipoUsuario() {
        return tipoUsuario;
    }

    public double getDescuento() {
        return descuento;
    }

    // ── Setters ─────────────────────────────────────────────
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }

    public void setTipoUsuario(TipoUsuario tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    /**
     * Valida que el descuento esté en el rango [0.0, 1.0].
     * Lanza IllegalArgumentException si está fuera del rango.
     */
    public void setDescuento(double descuento) {
        if (descuento < 0.0 || descuento > 1.0) {
            throw new IllegalArgumentException(
                    "El descuento debe estar entre 0.0 y 1.0. Valor recibido: " + descuento);
        }
        this.descuento = descuento;
    }

    // ── toString ────────────────────────────────────────────
    @Override
    public String toString() {
        return "Usuario{" +
                "nombre='" + nombre + '\'' +
                ", identificacion='" + identificacion + '\'' +
                ", tipo=" + tipoUsuario +
                ", descuento=" + (descuento * 100) + "%" +
                '}';
    }
}