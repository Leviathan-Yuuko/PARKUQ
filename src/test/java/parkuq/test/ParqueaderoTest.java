package parkuq.test;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import parkuq.model.*;
import parkuq.model.enums.*;
import parkuq.exception.*;

import java.util.List;

@DisplayName("Pruebas unitarias – Parqueadero")
class ParqueaderoTest {

    private Parqueadero parqueadero;

    @BeforeEach
    void setUp() throws Exception {
        parqueadero = new Parqueadero();

        // Espacios iniciales
        parqueadero.agregarEspacio(new EspacioParqueadero("A01", TipoEspacio.CARRO));
        parqueadero.agregarEspacio(new EspacioParqueadero("A02", TipoEspacio.CARRO));
        parqueadero.agregarEspacio(new EspacioParqueadero("B01", TipoEspacio.MOTOCICLETA));
        parqueadero.agregarEspacio(new EspacioParqueadero("C01", TipoEspacio.BICICLETA));

        // Tarifas iniciales
        parqueadero.agregarTarifa(new Tarifa(TipoVehiculo.CARRO,        5000.0, 0.0));
        parqueadero.agregarTarifa(new Tarifa(TipoVehiculo.MOTOCICLETA,  3000.0, 0.0));
        parqueadero.agregarTarifa(new Tarifa(TipoVehiculo.BICICLETA,    1000.0, 0.0));

        // Usuario autorizado con descuento
        parqueadero.registrarUsuario(
                new Usuario("Laura Gómez", "1094000001", TipoUsuario.DOCENTE, 0.20));
    }

    // ══════════════════════════════════════════════════
    // registrarIngreso()
    // ══════════════════════════════════════════════════

    @Test
    @DisplayName("Registrar ingreso de carro con espacio disponible")
    void testRegistrarIngresoExitoso() throws Exception {
        parqueadero.registrarIngreso("ABC123", TipoVehiculo.CARRO,
                "Juan Pérez", "1094567890");
        List<Vehiculo> dentro = parqueadero.getVehiculosDentro();
        assertEquals(1, dentro.size());
        assertEquals("ABC123", dentro.get(0).getPlaca());
    }

    @Test
    @DisplayName("Registrar ingreso de moto con espacio disponible")
    void testRegistrarIngresoMoto() throws Exception {
        parqueadero.registrarIngreso("XYZ999", TipoVehiculo.MOTOCICLETA,
                "Carlos Ríos", "1094000002");
        assertEquals(1, parqueadero.getVehiculosDentro().size());
    }

    @Test
    @DisplayName("Registrar ingreso de bicicleta con espacio disponible")
    void testRegistrarIngresoBicicleta() throws Exception {
        parqueadero.registrarIngreso("BIC001", TipoVehiculo.BICICLETA,
                "Ana Torres", "1094000003");
        assertEquals(1, parqueadero.getVehiculosDentro().size());
    }

    @Test
    @DisplayName("Lanza excepción si la placa ya está dentro del parqueadero")
    void testRegistrarIngresoPlacaDuplicada() throws Exception {
        parqueadero.registrarIngreso("ABC123", TipoVehiculo.CARRO,
                "Juan Pérez", "1094567890");
        assertThrows(PlacaDuplicadaException.class,
                () -> parqueadero.registrarIngreso("ABC123", TipoVehiculo.CARRO,
                        "Otro", "9999999"));
    }

    @Test
    @DisplayName("Lanza excepción si no hay espacios disponibles para el tipo")
    void testRegistrarIngresoSinEspacios() throws Exception {
        // Llenar ambos espacios de carro
        parqueadero.registrarIngreso("CAR001", TipoVehiculo.CARRO, "P1", "ID1");
        parqueadero.registrarIngreso("CAR002", TipoVehiculo.CARRO, "P2", "ID2");

        // Tercer carro no debería entrar
        assertThrows(SinEspacioDisponibleException.class,
                () -> parqueadero.registrarIngreso("CAR003", TipoVehiculo.CARRO,
                        "P3", "ID3"));
    }

    @Test
    @DisplayName("El espacio queda OCUPADO tras registrar el ingreso")
    void testEspacioOcupadoTrasIngreso() throws Exception {
        parqueadero.registrarIngreso("ABC123", TipoVehiculo.CARRO,
                "Juan Pérez", "1094567890");
        long ocupados = parqueadero.getEspacios().stream()
                .filter(e -> e.getEstado() == EstadoEspacio.OCUPADO).count();
        assertEquals(1, ocupados);
    }

    // ══════════════════════════════════════════════════
    // registrarSalida()
    // ══════════════════════════════════════════════════

    @Test
    @DisplayName("Registrar salida retorna un valor mayor o igual a 0")
    void testRegistrarSalidaRetornaValorPositivo() throws Exception {
        parqueadero.registrarIngreso("ABC123", TipoVehiculo.CARRO,
                "Juan Pérez", "1094567890");
        double total = parqueadero.registrarSalida("ABC123");
        assertTrue(total >= 0.0);
    }

    @Test
    @DisplayName("Tras registrar salida el vehículo ya no está dentro")
    void testVehiculoFueraTrasRegistrarSalida() throws Exception {
        parqueadero.registrarIngreso("ABC123", TipoVehiculo.CARRO,
                "Juan Pérez", "1094567890");
        parqueadero.registrarSalida("ABC123");
        List<Vehiculo> dentro = parqueadero.getVehiculosDentro();
        assertTrue(dentro.isEmpty());
    }

    @Test
    @DisplayName("Tras la salida el espacio queda DISPONIBLE")
    void testEspacioDisponibleTrasSalida() throws Exception {
        parqueadero.registrarIngreso("ABC123", TipoVehiculo.CARRO,
                "Juan Pérez", "1094567890");
        parqueadero.registrarSalida("ABC123");
        long disponibles = parqueadero.getEspacios().stream()
                .filter(EspacioParqueadero::isDisponible).count();
        // Los 4 espacios deben estar disponibles de nuevo
        assertEquals(4, disponibles);
    }

    @Test
    @DisplayName("Lanza excepción al intentar registrar salida de vehículo no ingresado")
    void testSalidaVehiculoNoIngresado() {
        assertThrows(VehiculoNoEncontradoException.class,
                () -> parqueadero.registrarSalida("NOEXISTE"));
    }

    @Test
    @DisplayName("Lanza excepción al registrar salida de vehículo que ya salió")
    void testSalidaVehiculoYaSalio() throws Exception {
        parqueadero.registrarIngreso("ABC123", TipoVehiculo.CARRO,
                "Juan Pérez", "1094567890");
        parqueadero.registrarSalida("ABC123");
        assertThrows(VehiculoNoEncontradoException.class,
                () -> parqueadero.registrarSalida("ABC123"));
    }

    @Test
    @DisplayName("Aplica descuento a usuario autorizado en la salida")
    void testDescuentoUsuarioAutorizado() throws Exception {
        // Laura Gómez es docente con 20% de descuento (id: 1094000001)
        parqueadero.registrarIngreso("MOTO01", TipoVehiculo.MOTOCICLETA,
                "Laura Gómez", "1094000001");

        // Forzar horaIngreso a 60 min atrás para tener un valor calculable
        Vehiculo v = parqueadero.getVehiculosDentro().get(0);
        v.setHoraIngreso(v.getHoraIngreso().minusMinutes(60));

        double total = parqueadero.registrarSalida("MOTO01");
        // $3000/hora * 1h * (1 - 0.20) = $2400
        assertEquals(2400.0, total, 10.0);  // ±10 por décimas de segundo
    }

    // ══════════════════════════════════════════════════
    // consultas y espacios
    // ══════════════════════════════════════════════════

    @Test
    @DisplayName("consultarEspaciosDisponibles retorna todos los espacios al inicio")
    void testEspaciosDisponiblesInicio() {
        List<EspacioParqueadero> disponibles = parqueadero.getEspaciosDisponibles();
        assertEquals(4, disponibles.size());
    }

    @Test
    @DisplayName("consultarEspaciosDisponibles disminuye tras un ingreso")
    void testEspaciosDisponiblesDisminuyeTrasIngreso() throws Exception {
        parqueadero.registrarIngreso("ABC123", TipoVehiculo.CARRO,
                "Juan Pérez", "1094567890");
        assertEquals(3, parqueadero.getEspaciosDisponibles().size());
    }

    @Test
    @DisplayName("getVehiculosDentro está vacía al inicio")
    void testVehiculosDentroVacioInicio() {
        assertTrue(parqueadero.getVehiculosDentro().isEmpty());
    }

    // ══════════════════════════════════════════════════
    // Gestión de espacios (admin)
    // ══════════════════════════════════════════════════

    @Test
    @DisplayName("agregarEspacio incrementa el total de espacios")
    void testAgregarEspacio() {
        int antes = parqueadero.getEspacios().size();
        parqueadero.agregarEspacio(new EspacioParqueadero("A03", TipoEspacio.CARRO));
        assertEquals(antes + 1, parqueadero.getEspacios().size());
    }

    @Test
    @DisplayName("deshabilitarEspacio cambia estado a FUERA_DE_SERVICIO")
    void testDeshabilitarEspacio() throws Exception {
        parqueadero.deshabilitarEspacio("A01");
        EspacioParqueadero e = parqueadero.buscarEspacioPorCodigo("A01");
        assertEquals(EstadoEspacio.FUERA_DE_SERVICIO, e.getEstado());
    }

    @Test
    @DisplayName("Un espacio FUERA_DE_SERVICIO no se asigna en el ingreso")
    void testEspacioFueraDeServicioNoSeAsigna() throws Exception {
        // Deshabilitar ambos espacios de carro
        parqueadero.deshabilitarEspacio("A01");
        parqueadero.deshabilitarEspacio("A02");
        assertThrows(SinEspacioDisponibleException.class,
                () -> parqueadero.registrarIngreso("CAR001", TipoVehiculo.CARRO,
                        "P1", "ID1"));
    }

    // ══════════════════════════════════════════════════
    // Gestión de tarifas (admin)
    // ══════════════════════════════════════════════════

    @Test
    @DisplayName("agregarTarifa persiste en la lista de tarifas")
    void testAgregarTarifa() {
        int antes = parqueadero.getTarifas().size();
        parqueadero.agregarTarifa(new Tarifa(TipoVehiculo.CARRO, 8000.0, 0.0));
        assertEquals(antes + 1, parqueadero.getTarifas().size());
    }

    // ══════════════════════════════════════════════════
    // Reportes
    // ══════════════════════════════════════════════════

    @Test
    @DisplayName("totalVehiculosDelDia es 0 al inicio")
    void testTotalVehiculosDelDiaInicio() {
        assertEquals(0, parqueadero.totalVehiculosDelDia());
    }

    @Test
    @DisplayName("totalVehiculosDelDia aumenta con cada ingreso")
    void testTotalVehiculosDelDiaAumenta() throws Exception {
        parqueadero.registrarIngreso("CAR001", TipoVehiculo.CARRO, "P1", "ID1");
        parqueadero.registrarIngreso("MOT001", TipoVehiculo.MOTOCICLETA, "P2", "ID2");
        assertEquals(2, parqueadero.totalVehiculosDelDia());
    }

    @Test
    @DisplayName("ingresosGenerados es 0.0 si no hay salidas")
    void testIngresosGeneradosSinSalidas() throws Exception {
        parqueadero.registrarIngreso("ABC123", TipoVehiculo.CARRO,
                "Juan Pérez", "1094567890");
        assertEquals(0.0, parqueadero.ingresosGenerados(), 0.01);
    }

    @Test
    @DisplayName("ingresosGenerados aumenta tras registrar una salida")
    void testIngresosGeneradosTrasSalida() throws Exception {
        parqueadero.registrarIngreso("ABC123", TipoVehiculo.CARRO,
                "Juan Pérez", "1094567890");
        Vehiculo v = parqueadero.getVehiculosDentro().get(0);
        v.setHoraIngreso(v.getHoraIngreso().minusMinutes(60));
        parqueadero.registrarSalida("ABC123");
        assertTrue(parqueadero.ingresosGenerados() > 0.0);
    }
}