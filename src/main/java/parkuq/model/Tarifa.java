package parkuq.model;

import parkuq.model.enums.TipoVehiculo;

public class Tarifa {

    private TipoVehiculo tipoVehiculo;
    private double       valorPorHora;
    private double       descuento; // descuento base de la tarifa (0.0 a 1.0)

    // ── Constructor ─────────────────────────────────────────
    public Tarifa(TipoVehiculo tipoVehiculo, double valorPorHora, double descuento) {
        this.tipoVehiculo = tipoVehiculo;
        this.valorPorHora = valorPorHora;
        this.descuento    = descuento;
    }

    // ── Lógica de negocio ───────────────────────────────────

    /**
     * Calcula el costo total según los minutos de permanencia
     * y un descuento adicional por tipo de usuario.
     *
     * @param minutos          Tiempo de permanencia en minutos
     * @param descuentoUsuario Descuento adicional del usuario (0.0 a 1.0)
     * @return Valor total a pagar
     */
    public double calcularCosto(long minutos, double descuentoUsuario) {
        double horas          = minutos / 60.0;
        double descuentoTotal = Math.min(this.descuento + descuentoUsuario, 1.0);
        return valorPorHora * horas * (1.0 - descuentoTotal);
    }

    // ── Getters ─────────────────────────────────────────────
    public TipoVehiculo getTipoVehiculo() {
        return tipoVehiculo;
    }

    public double getValorPorHora() {
        return valorPorHora;
    }

    public double getDescuento() {
        return descuento;
    }

    // ── Setters ─────────────────────────────────────────────
    public void setTipoVehiculo(TipoVehiculo tipoVehiculo) {
        this.tipoVehiculo = tipoVehiculo;
    }

    public void setValorPorHora(double valorPorHora) {
        this.valorPorHora = valorPorHora;
    }

    public void setDescuento(double descuento) {
        this.descuento = descuento;
    }

    // ── toString ────────────────────────────────────────────
    @Override
    public String toString() {
        return "Tarifa{" +
                "tipo=" + tipoVehiculo +
                ", valorPorHora=$" + valorPorHora +
                ", descuento=" + (descuento * 100) + "%" +
                '}';
    }
}