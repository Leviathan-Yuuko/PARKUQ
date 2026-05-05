package parkuq.exception;

public class VehiculoNoEncontradoException extends Exception {
    public VehiculoNoEncontradoException(String placa) {
        super("No se encontró ningún vehículo activo con placa '" + placa + "'.");
    }
}