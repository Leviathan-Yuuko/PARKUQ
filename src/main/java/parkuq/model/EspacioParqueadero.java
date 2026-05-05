package parkuq.model;

import parkuq.model.enums.EstadoEspacio;
import parkuq.model.enums.TipoEspacio;

public class EspacioParqueadero {

    private String        codigo;
    private TipoEspacio   tipoEspacio;
    private EstadoEspacio estado;
    private Vehiculo      vehiculoAsignado;

    // ── Constructor ─────────────────────────────────────────
    public EspacioParqueadero(String codigo, TipoEspacio tipoEspacio) {
        this.codigo           = codigo;
        this.tipoEspacio      = tipoEspacio;
        this.estado           = EstadoEspacio.DISPONIBLE;
        this.vehiculoAsignado = null;
    }

    // ── Método de utilidad ──────────────────────────────────
    public boolean isDisponible() {
        return this.estado == EstadoEspacio.DISPONIBLE;
    }

    // ── Getters ─────────────────────────────────────────────
    public String getCodigo() {
        return codigo;
    }

    public TipoEspacio getTipoEspacio() {
        return tipoEspacio;
    }

    public EstadoEspacio getEstado() {
        return estado;
    }

    public Vehiculo getVehiculoAsignado() {
        return vehiculoAsignado;
    }

    // ── Setters ─────────────────────────────────────────────
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public void setTipoEspacio(TipoEspacio tipoEspacio) {
        this.tipoEspacio = tipoEspacio;
    }

    public void setEstado(EstadoEspacio estado) {
        this.estado = estado;
    }

    public void setVehiculoAsignado(Vehiculo vehiculoAsignado) {
        this.vehiculoAsignado = vehiculoAsignado;
    }

    // ── toString ────────────────────────────────────────────
    @Override
    public String toString() {
        return "EspacioParqueadero{" +
                "codigo='" + codigo + '\'' +
                ", tipo=" + tipoEspacio +
                ", estado=" + estado +
                ", vehiculo=" + (vehiculoAsignado != null ? vehiculoAsignado.getPlaca() : "ninguno") +
                '}';
    }
}