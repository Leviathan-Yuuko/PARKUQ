package parkuq.exception;

public class SinEspacioDisponibleException extends Exception {
    public SinEspacioDisponibleException(String tipoVehiculo) {
        super("No hay espacios disponibles para el tipo de vehículo: " + tipoVehiculo + ".");
    }
}