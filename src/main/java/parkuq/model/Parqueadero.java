package parkuq.model;

import parkuq.exception.PlacaDuplicadaException;
import parkuq.exception.SinEspacioDisponibleException;
import parkuq.exception.VehiculoNoEncontradoException;
import parkuq.model.enums.EstadoEspacio;
import parkuq.model.enums.TipoEspacio;
import parkuq.model.enums.TipoVehiculo;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Parqueadero {

    private final List<Vehiculo>           vehiculos = new ArrayList<>();
    private final List<EspacioParqueadero> espacios  = new ArrayList<>();
    private final List<Usuario>            usuarios  = new ArrayList<>();
    private final List<Tarifa>             tarifas   = new ArrayList<>();

    // Acumulado de ingresos del día (solo salidas registradas)
    private double ingresosDelDia = 0.0;

    // ══════════════════════════════════════════════════════════
    // OPERACIONES DE OPERADOR
    // ══════════════════════════════════════════════════════════

    /**
     * Registra el ingreso de un vehículo al parqueadero.
     * Asigna automáticamente el primer espacio disponible compatible.
     *
     * @throws PlacaDuplicadaException       si el vehículo ya está dentro
     * @throws SinEspacioDisponibleException si no hay espacio disponible
     */
    public void registrarIngreso(String placa, TipoVehiculo tipo,
                                 String conductor, String identificacion)
            throws PlacaDuplicadaException, SinEspacioDisponibleException {

        // 1. Validar placa duplicada
        boolean yaEsta = vehiculos.stream()
                .anyMatch(v -> v.getPlaca().equalsIgnoreCase(placa)
                        && v.isDentroDelParqueadero());
        if (yaEsta) throw new PlacaDuplicadaException(placa);

        // 2. Buscar espacio disponible compatible con el tipo de vehículo
        TipoEspacio tipoEspacio = TipoEspacio.valueOf(tipo.name());
        EspacioParqueadero espacio = espacios.stream()
                .filter(e -> e.isDisponible()
                        && e.getTipoEspacio() == tipoEspacio)
                .findFirst()
                .orElseThrow(() -> new SinEspacioDisponibleException(tipo.name()));

        // 3. Crear vehículo y asignar espacio
        Vehiculo vehiculo = new Vehiculo(placa.toUpperCase(), tipo,
                conductor, identificacion,
                espacio.getCodigo());
        espacio.setEstado(EstadoEspacio.OCUPADO);
        espacio.setVehiculoAsignado(vehiculo);
        vehiculos.add(vehiculo);
    }

    /**
     * Registra la salida de un vehículo, calcula el costo y libera el espacio.
     *
     * @return Valor total a pagar
     * @throws VehiculoNoEncontradoException si la placa no está dentro
     * @throws Exception                     si no hay tarifa configurada
     */
    public double registrarSalida(String placa)
            throws VehiculoNoEncontradoException, Exception {

        // 1. Buscar vehículo activo
        Vehiculo vehiculo = vehiculos.stream()
                .filter(v -> v.getPlaca().equalsIgnoreCase(placa)
                        && v.isDentroDelParqueadero())
                .findFirst()
                .orElseThrow(() -> new VehiculoNoEncontradoException(placa));

        // 2. Calcular tiempo de permanencia en minutos
        long minutos = ChronoUnit.MINUTES.between(
                vehiculo.getHoraIngreso(), LocalDateTime.now());

        // 3. Buscar descuento del conductor (si es usuario autorizado)
        double descuentoUsuario = usuarios.stream()
                .filter(u -> u.getIdentificacion()
                        .equals(vehiculo.getIdentificacionConductor()))
                .mapToDouble(Usuario::getDescuento)
                .findFirst()
                .orElse(0.0);

        // 4. Obtener tarifa y calcular costo
        Tarifa tarifa = obtenerTarifa(vehiculo.getTipoVehiculo());
        double total  = tarifa.calcularCosto(minutos, descuentoUsuario);

        // 5. Liberar espacio
        espacios.stream()
                .filter(e -> e.getCodigo().equals(vehiculo.getEspacioAsignado()))
                .findFirst()
                .ifPresent(e -> {
                    e.setEstado(EstadoEspacio.DISPONIBLE);
                    e.setVehiculoAsignado(null);
                });

        // 6. Marcar vehículo como salido y acumular ingresos
        vehiculo.setDentroDelParqueadero(false);
        ingresosDelDia += total;

        return total;
    }

    // ══════════════════════════════════════════════════════════
    // OPERACIONES DE ADMINISTRADOR
    // ══════════════════════════════════════════════════════════

    public void agregarEspacio(EspacioParqueadero espacio) {
        espacios.add(espacio);
    }

    public void agregarTarifa(Tarifa tarifa) {
        tarifas.add(tarifa);
    }

    public void registrarUsuario(Usuario usuario) {
        usuarios.add(usuario);
    }

    /**
     * Deshabilita un espacio por mantenimiento.
     *
     * @throws Exception si el código no existe o el espacio está ocupado
     */
    public void deshabilitarEspacio(String codigo) throws Exception {
        EspacioParqueadero espacio = buscarEspacioPorCodigo(codigo);
        if (espacio.getEstado() == EstadoEspacio.OCUPADO)
            throw new Exception("No se puede deshabilitar: el espacio " + codigo + " está ocupado.");
        espacio.setEstado(EstadoEspacio.FUERA_DE_SERVICIO);
    }

    public EspacioParqueadero buscarEspacioPorCodigo(String codigo) throws Exception {
        return espacios.stream()
                .filter(e -> e.getCodigo().equalsIgnoreCase(codigo))
                .findFirst()
                .orElseThrow(() -> new Exception("Espacio con código '" + codigo + "' no encontrado."));
    }

    // ══════════════════════════════════════════════════════════
    // REPORTES
    // ══════════════════════════════════════════════════════════

    /** Total de vehículos que han ingresado en el día (incluye los que ya salieron). */
    public int totalVehiculosDelDia() {
        return vehiculos.size();
    }

    /** Total de dinero recaudado en el día (solo por salidas registradas). */
    public double ingresosGenerados() {
        return ingresosDelDia;
    }

    // ══════════════════════════════════════════════════════════
    // CONSULTAS
    // ══════════════════════════════════════════════════════════

    public List<Vehiculo> getVehiculosDentro() {
        return vehiculos.stream()
                .filter(Vehiculo::isDentroDelParqueadero)
                .collect(Collectors.toList());
    }

    public List<EspacioParqueadero> getEspaciosDisponibles() {
        return espacios.stream()
                .filter(EspacioParqueadero::isDisponible)
                .collect(Collectors.toList());
    }

    public List<EspacioParqueadero> getEspacios() {
        return espacios;
    }

    public List<Tarifa> getTarifas() {
        return tarifas;
    }

    public List<Usuario> getUsuarios() {
        return usuarios;
    }

    // ══════════════════════════════════════════════════════════
    // PRIVADOS
    // ══════════════════════════════════════════════════════════

    private Tarifa obtenerTarifa(TipoVehiculo tipo) throws Exception {
        return tarifas.stream()
                .filter(t -> t.getTipoVehiculo() == tipo)
                .findFirst()
                .orElseThrow(() -> new Exception(
                        "No hay tarifa configurada para el tipo: " + tipo));
    }
}