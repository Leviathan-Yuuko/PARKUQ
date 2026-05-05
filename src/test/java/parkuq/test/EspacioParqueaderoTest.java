package parkuq.test;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import parkuq.model.EspacioParqueadero;
import parkuq.model.Vehiculo;
import parkuq.model.enums.EstadoEspacio;
import parkuq.model.enums.TipoEspacio;
import parkuq.model.enums.TipoVehiculo;

@DisplayName("Pruebas unitarias – EspacioParqueadero")
class EspacioParqueaderoTest {

    private EspacioParqueadero espacioCarro;
    private EspacioParqueadero espacioMoto;
    private EspacioParqueadero espacioBici;
    private Vehiculo vehiculoPrueba;

    @BeforeEach
    void setUp() {
        espacioCarro   = new EspacioParqueadero("A01", TipoEspacio.CARRO);
        espacioMoto    = new EspacioParqueadero("B03", TipoEspacio.MOTOCICLETA);
        espacioBici    = new EspacioParqueadero("C05", TipoEspacio.BICICLETA);
        vehiculoPrueba = new Vehiculo("ABC123", TipoVehiculo.CARRO,
                "Juan Pérez", "1094567890", "A01");
    }

    // ──────────────────────────────────────────────────
    // Constructor y getters
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("Constructor asigna código del espacio correctamente")
    void testCodigo() {
        assertEquals("A01", espacioCarro.getCodigo());
    }

    @Test
    @DisplayName("Constructor asigna tipo de espacio correctamente")
    void testTipoEspacio() {
        assertEquals(TipoEspacio.CARRO, espacioCarro.getTipoEspacio());
        assertEquals(TipoEspacio.MOTOCICLETA, espacioMoto.getTipoEspacio());
        assertEquals(TipoEspacio.BICICLETA, espacioBici.getTipoEspacio());
    }

    @Test
    @DisplayName("Estado inicial del espacio es DISPONIBLE")
    void testEstadoInicialDisponible() {
        assertEquals(EstadoEspacio.DISPONIBLE, espacioCarro.getEstado());
    }

    @Test
    @DisplayName("Vehículo asignado inicial es null")
    void testVehiculoAsignadoInicialNull() {
        assertNull(espacioCarro.getVehiculoAsignado());
    }

    // ──────────────────────────────────────────────────
    // isDisponible()
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("isDisponible() retorna true cuando el estado es DISPONIBLE")
    void testIsDisponibleTrue() {
        assertTrue(espacioCarro.isDisponible());
    }

    @Test
    @DisplayName("isDisponible() retorna false cuando el estado es OCUPADO")
    void testIsDisponibleFalseOcupado() {
        espacioCarro.setEstado(EstadoEspacio.OCUPADO);
        assertFalse(espacioCarro.isDisponible());
    }

    @Test
    @DisplayName("isDisponible() retorna false cuando el estado es FUERA_DE_SERVICIO")
    void testIsDisponibleFalseFueraDeServicio() {
        espacioCarro.setEstado(EstadoEspacio.FUERA_DE_SERVICIO);
        assertFalse(espacioCarro.isDisponible());
    }

    // ──────────────────────────────────────────────────
    // Setters de estado
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("setEstado cambia a OCUPADO correctamente")
    void testSetEstadoOcupado() {
        espacioCarro.setEstado(EstadoEspacio.OCUPADO);
        assertEquals(EstadoEspacio.OCUPADO, espacioCarro.getEstado());
    }

    @Test
    @DisplayName("setEstado cambia a FUERA_DE_SERVICIO correctamente")
    void testSetEstadoFueraDeServicio() {
        espacioCarro.setEstado(EstadoEspacio.FUERA_DE_SERVICIO);
        assertEquals(EstadoEspacio.FUERA_DE_SERVICIO, espacioCarro.getEstado());
    }

    @Test
    @DisplayName("setEstado puede regresar a DISPONIBLE desde OCUPADO")
    void testSetEstadoDeOcupadoADisponible() {
        espacioCarro.setEstado(EstadoEspacio.OCUPADO);
        espacioCarro.setEstado(EstadoEspacio.DISPONIBLE);
        assertEquals(EstadoEspacio.DISPONIBLE, espacioCarro.getEstado());
    }

    // ──────────────────────────────────────────────────
    // Asignación de vehículo
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("setVehiculoAsignado asigna un vehículo correctamente")
    void testSetVehiculoAsignado() {
        espacioCarro.setVehiculoAsignado(vehiculoPrueba);
        assertEquals(vehiculoPrueba, espacioCarro.getVehiculoAsignado());
    }

    @Test
    @DisplayName("setVehiculoAsignado acepta null para liberar el espacio")
    void testLiberarEspacio() {
        espacioCarro.setVehiculoAsignado(vehiculoPrueba);
        espacioCarro.setEstado(EstadoEspacio.DISPONIBLE);
        espacioCarro.setVehiculoAsignado(null);
        assertNull(espacioCarro.getVehiculoAsignado());
        assertTrue(espacioCarro.isDisponible());
    }

    // ──────────────────────────────────────────────────
    // Flujo completo: ingreso → salida
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("Flujo completo: disponible → ocupado → disponible")
    void testFlujoCicloCompleto() {
        assertTrue(espacioCarro.isDisponible());

        // Ingreso: asignar vehículo y marcar ocupado
        espacioCarro.setVehiculoAsignado(vehiculoPrueba);
        espacioCarro.setEstado(EstadoEspacio.OCUPADO);
        assertFalse(espacioCarro.isDisponible());
        assertNotNull(espacioCarro.getVehiculoAsignado());

        // Salida: liberar espacio
        espacioCarro.setVehiculoAsignado(null);
        espacioCarro.setEstado(EstadoEspacio.DISPONIBLE);
        assertTrue(espacioCarro.isDisponible());
        assertNull(espacioCarro.getVehiculoAsignado());
    }

    // ──────────────────────────────────────────────────
    // Casos borde
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("Código del espacio no es null ni vacío")
    void testCodigoNoNuloNoVacio() {
        assertNotNull(espacioMoto.getCodigo());
        assertFalse(espacioMoto.getCodigo().isBlank());
    }

    @Test
    @DisplayName("Dos espacios con diferente código son distintos objetos")
    void testDosEspaciosDistintos() {
        EspacioParqueadero otro = new EspacioParqueadero("A02", TipoEspacio.CARRO);
        assertNotSame(espacioCarro, otro);
        assertNotEquals(espacioCarro.getCodigo(), otro.getCodigo());
    }
}