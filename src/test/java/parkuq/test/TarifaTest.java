package parkuq.test;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import parkuq.model.Tarifa;
import parkuq.model.enums.TipoVehiculo;

@DisplayName("Pruebas unitarias – Tarifa")
class TarifaTest {

    private Tarifa tarifaCarro;
    private Tarifa tarifaMoto;
    private Tarifa tarifaBicicleta;

    @BeforeEach
    void setUp() {
        // Tarifa carro: $5000/hora, sin descuento
        tarifaCarro      = new Tarifa(TipoVehiculo.CARRO, 5000.0, 0.0);
        // Tarifa moto: $3000/hora, sin descuento
        tarifaMoto       = new Tarifa(TipoVehiculo.MOTOCICLETA, 3000.0, 0.0);
        // Tarifa bicicleta: $1000/hora, sin descuento
        tarifaBicicleta  = new Tarifa(TipoVehiculo.BICICLETA, 1000.0, 0.0);
    }

    // ──────────────────────────────────────────────────
    // Constructor y getters
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("Constructor asigna tipo de vehículo correctamente")
    void testConstructorTipoVehiculo() {
        assertEquals(TipoVehiculo.CARRO, tarifaCarro.getTipoVehiculo());
    }

    @Test
    @DisplayName("Constructor asigna valor por hora correctamente")
    void testConstructorValorPorHora() {
        assertEquals(5000.0, tarifaCarro.getValorPorHora(), 0.01);
    }

    @Test
    @DisplayName("Constructor asigna descuento correctamente")
    void testConstructorDescuento() {
        Tarifa tarifaConDescuento = new Tarifa(TipoVehiculo.CARRO, 5000.0, 0.2);
        assertEquals(0.2, tarifaConDescuento.getDescuento(), 0.001);
    }

    // ──────────────────────────────────────────────────
    // calcularCosto() sin descuento
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("Costo exacto para 60 minutos (1 hora) sin descuento")
    void testCalcularCostoUnaHora() {
        double costo = tarifaCarro.calcularCosto(60, 0.0);
        assertEquals(5000.0, costo, 0.01);
    }

    @Test
    @DisplayName("Costo para 30 minutos (media hora) sin descuento")
    void testCalcularCostoMediaHora() {
        double costo = tarifaCarro.calcularCosto(30, 0.0);
        assertEquals(2500.0, costo, 0.01);
    }

    @Test
    @DisplayName("Costo para 120 minutos (2 horas) sin descuento")
    void testCalcularCostoDosHoras() {
        double costo = tarifaMoto.calcularCosto(120, 0.0);
        assertEquals(6000.0, costo, 0.01);
    }

    @Test
    @DisplayName("Costo para 0 minutos es 0")
    void testCalcularCostoCeroMinutos() {
        double costo = tarifaCarro.calcularCosto(0, 0.0);
        assertEquals(0.0, costo, 0.01);
    }

    // ──────────────────────────────────────────────────
    // calcularCosto() con descuento
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("Descuento del 20% se aplica correctamente a 60 minutos")
    void testCalcularCostoConDescuento20() {
        // $5000 * 1h * (1 - 0.20) = $4000
        double costo = tarifaCarro.calcularCosto(60, 0.20);
        assertEquals(4000.0, costo, 0.01);
    }

    @Test
    @DisplayName("Descuento del 50% reduce el costo a la mitad")
    void testCalcularCostoConDescuento50() {
        double costo = tarifaCarro.calcularCosto(60, 0.50);
        assertEquals(2500.0, costo, 0.01);
    }

    @Test
    @DisplayName("Descuento del 100% resulta en costo cero")
    void testCalcularCostoConDescuento100() {
        double costo = tarifaCarro.calcularCosto(60, 1.0);
        assertEquals(0.0, costo, 0.01);
    }

    // ──────────────────────────────────────────────────
    // Setters
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("setValorPorHora actualiza el valor correctamente")
    void testSetValorPorHora() {
        tarifaCarro.setValorPorHora(8000.0);
        assertEquals(8000.0, tarifaCarro.getValorPorHora(), 0.01);
    }

    @Test
    @DisplayName("setDescuento actualiza el descuento correctamente")
    void testSetDescuento() {
        tarifaMoto.setDescuento(0.15);
        assertEquals(0.15, tarifaMoto.getDescuento(), 0.001);
    }

    // ──────────────────────────────────────────────────
    // Casos borde
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("Costo correcto para bicicleta 45 minutos sin descuento")
    void testCalcularCostoBicicleta45Min() {
        // $1000 * (45/60) = $750
        double costo = tarifaBicicleta.calcularCosto(45, 0.0);
        assertEquals(750.0, costo, 0.01);
    }

    @Test
    @DisplayName("Costo correcto para moto 90 minutos con 10% descuento")
    void testCalcularCostoMoto90MinConDescuento() {
        // $3000 * 1.5h * 0.9 = $4050
        double costo = tarifaMoto.calcularCosto(90, 0.10);
        assertEquals(4050.0, costo, 0.01);
    }
}