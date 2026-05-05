package parkuq.test;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import parkuq.model.Vehiculo;
import parkuq.model.enums.TipoVehiculo;

import java.time.LocalDateTime;

@DisplayName("Pruebas unitarias – Vehiculo")
class VehiculoTest {

    private Vehiculo carro;
    private Vehiculo moto;
    private Vehiculo bicicleta;

    @BeforeEach
    void setUp() {
        carro     = new Vehiculo("ABC123", TipoVehiculo.CARRO,
                "Juan Pérez", "1094567890", "A01");
        moto      = new Vehiculo("XYZ999", TipoVehiculo.MOTOCICLETA,
                "Laura Gómez", "1094000001", "B03");
        bicicleta = new Vehiculo("BIC001", TipoVehiculo.BICICLETA,
                "Carlos Ríos", "1094000002", "C05");
    }

    // ──────────────────────────────────────────────────
    // Constructor y getters
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("Constructor asigna placa correctamente")
    void testPlaca() {
        assertEquals("ABC123", carro.getPlaca());
    }

    @Test
    @DisplayName("Constructor asigna tipo de vehículo correctamente")
    void testTipoVehiculo() {
        assertEquals(TipoVehiculo.CARRO, carro.getTipoVehiculo());
        assertEquals(TipoVehiculo.MOTOCICLETA, moto.getTipoVehiculo());
        assertEquals(TipoVehiculo.BICICLETA, bicicleta.getTipoVehiculo());
    }

    @Test
    @DisplayName("Constructor asigna nombre del conductor correctamente")
    void testNombreConductor() {
        assertEquals("Juan Pérez", carro.getNombreConductor());
    }

    @Test
    @DisplayName("Constructor asigna identificación del conductor correctamente")
    void testIdentificacion() {
        assertEquals("1094567890", carro.getIdentificacionConductor());
    }

    @Test
    @DisplayName("Constructor asigna espacio asignado correctamente")
    void testEspacioAsignado() {
        assertEquals("A01", carro.getEspacioAsignado());
    }

    @Test
    @DisplayName("horaIngreso se asigna automáticamente al crear el vehículo")
    void testHoraIngresoNoNula() {
        assertNotNull(carro.getHoraIngreso());
    }

    @Test
    @DisplayName("horaIngreso es anterior o igual al momento actual")
    void testHoraIngresoAntesOIgualAhora() {
        assertTrue(carro.getHoraIngreso().isBefore(LocalDateTime.now())
                || carro.getHoraIngreso().isEqual(LocalDateTime.now()));
    }

    @Test
    @DisplayName("Al crear el vehículo está marcado como dentro del parqueadero")
    void testDentroParqueaderoAlCrear() {
        assertTrue(carro.isDentroDelParqueadero());
    }

    // ──────────────────────────────────────────────────
    // Setters
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("setDentroDelParqueadero cambia el estado a false correctamente")
    void testSetDentroDelParqueaderoFalse() {
        carro.setDentroDelParqueadero(false);
        assertFalse(carro.isDentroDelParqueadero());
    }

    @Test
    @DisplayName("setDentroDelParqueadero puede volverse a true")
    void testSetDentroDelParqueaderoTrue() {
        carro.setDentroDelParqueadero(false);
        carro.setDentroDelParqueadero(true);
        assertTrue(carro.isDentroDelParqueadero());
    }

    @Test
    @DisplayName("setEspacioAsignado actualiza el espacio correctamente")
    void testSetEspacioAsignado() {
        carro.setEspacioAsignado("A02");
        assertEquals("A02", carro.getEspacioAsignado());
    }

    @Test
    @DisplayName("setHoraIngreso actualiza la hora de ingreso correctamente")
    void testSetHoraIngreso() {
        LocalDateTime nuevaHora = LocalDateTime.of(2026, 4, 30, 8, 0);
        carro.setHoraIngreso(nuevaHora);
        assertEquals(nuevaHora, carro.getHoraIngreso());
    }

    // ──────────────────────────────────────────────────
    // Casos borde
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("Placa no es null ni vacía")
    void testPlacaNoNulaNoVacia() {
        assertNotNull(carro.getPlaca());
        assertFalse(carro.getPlaca().isBlank());
    }

    @Test
    @DisplayName("Dos vehículos con misma placa son distintos objetos")
    void testDosVehiculosMismaPlaca() {
        Vehiculo v2 = new Vehiculo("ABC123", TipoVehiculo.CARRO,
                "Otro Conductor", "9999999", "A02");
        assertNotSame(carro, v2);
        assertEquals(carro.getPlaca(), v2.getPlaca());
    }

    @Test
    @DisplayName("Identificación del conductor no es null")
    void testIdentificacionNoNula() {
        assertNotNull(moto.getIdentificacionConductor());
    }
}
