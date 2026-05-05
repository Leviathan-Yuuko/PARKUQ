package parkuq.model;

import parkuq.model.enums.TipoVehiculo;
import java.time.LocalDateTime;

public class Vehiculo {

    private String       placa;
    private TipoVehiculo tipoVehiculo;
    private String       nombreConductor;
    private String       identificacionConductor;
    private LocalDateTime horaIngreso;
    private String       espacioAsignado;
    private boolean      dentroDelParqueadero;

    // ── Constructor ─────────────────────────────────────────
    public Vehiculo(String placa, TipoVehiculo tipoVehiculo,
                    String nombreConductor, String identificacionConductor,
                    String espacioAsignado) {
        this.placa                   = placa;
        this.tipoVehiculo            = tipoVehiculo;
        this.nombreConductor         = nombreConductor;
        this.identificacionConductor = identificacionConductor;
        this.espacioAsignado         = espacioAsignado;
        this.horaIngreso             = LocalDateTime.now();
        this.dentroDelParqueadero    = true;
    }

    // ── Getters ─────────────────────────────────────────────
    public String getPlaca() {
        return placa;
    }

    public TipoVehiculo getTipoVehiculo() {
        return tipoVehiculo;
    }

    public String getNombreConductor() {
        return nombreConductor;
    }

    public String getIdentificacionConductor() {
        return identificacionConductor;
    }

    public LocalDateTime getHoraIngreso() {
        return horaIngreso;
    }

    public String getEspacioAsignado() {
        return espacioAsignado;
    }

    public boolean isDentroDelParqueadero() {
        return dentroDelParqueadero;
    }

    // ── Setters ─────────────────────────────────────────────
    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public void setNombreConductor(String nombreConductor) {
        this.nombreConductor = nombreConductor;
    }

    public void setIdentificacionConductor(String identificacionConductor) {
        this.identificacionConductor = identificacionConductor;
    }

    public void setHoraIngreso(LocalDateTime horaIngreso) {
        this.horaIngreso = horaIngreso;
    }

    public void setEspacioAsignado(String espacioAsignado) {
        this.espacioAsignado = espacioAsignado;
    }

    public void setDentroDelParqueadero(boolean dentroDelParqueadero) {
        this.dentroDelParqueadero = dentroDelParqueadero;
    }

    // ── toString ────────────────────────────────────────────
    @Override
    public String toString() {
        return "Vehiculo{" +
                "placa='" + placa + '\'' +
                ", tipo=" + tipoVehiculo +
                ", conductor='" + nombreConductor + '\'' +
                ", espacio='" + espacioAsignado + '\'' +
                ", dentro=" + dentroDelParqueadero +
                '}';
    }
}