package parkuq.test;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import parkuq.model.Usuario;
import parkuq.model.enums.TipoUsuario;

@DisplayName("Pruebas unitarias – Usuario")
class UsuarioTest {

    private Usuario estudiante;
    private Usuario docente;
    private Usuario administrativo;
    private Usuario visitante;

    @BeforeEach
    void setUp() {
        // Descuentos típicos del sistema
        estudiante     = new Usuario("María López",    "1094111111",
                TipoUsuario.ESTUDIANTE,     0.10);
        docente        = new Usuario("Prof. Martínez", "1094222222",
                TipoUsuario.DOCENTE,        0.20);
        administrativo = new Usuario("Ana Torres",     "1094333333",
                TipoUsuario.ADMINISTRATIVO, 0.15);
        visitante      = new Usuario("Pedro Ruiz",     "1094444444",
                TipoUsuario.VISITANTE,      0.0);
    }

    // ──────────────────────────────────────────────────
    // Constructor y getters
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("Constructor asigna nombre correctamente")
    void testNombre() {
        assertEquals("María López", estudiante.getNombre());
    }

    @Test
    @DisplayName("Constructor asigna identificación correctamente")
    void testIdentificacion() {
        assertEquals("1094111111", estudiante.getIdentificacion());
    }

    @Test
    @DisplayName("Constructor asigna tipo de usuario ESTUDIANTE")
    void testTipoEstudiante() {
        assertEquals(TipoUsuario.ESTUDIANTE, estudiante.getTipoUsuario());
    }

    @Test
    @DisplayName("Constructor asigna tipo de usuario DOCENTE")
    void testTipoDocente() {
        assertEquals(TipoUsuario.DOCENTE, docente.getTipoUsuario());
    }

    @Test
    @DisplayName("Constructor asigna tipo de usuario ADMINISTRATIVO")
    void testTipoAdministrativo() {
        assertEquals(TipoUsuario.ADMINISTRATIVO, administrativo.getTipoUsuario());
    }

    @Test
    @DisplayName("Constructor asigna tipo de usuario VISITANTE")
    void testTipoVisitante() {
        assertEquals(TipoUsuario.VISITANTE, visitante.getTipoUsuario());
    }

    @Test
    @DisplayName("Constructor asigna descuento de estudiante (10%)")
    void testDescuentoEstudiante() {
        assertEquals(0.10, estudiante.getDescuento(), 0.001);
    }

    @Test
    @DisplayName("Constructor asigna descuento de docente (20%)")
    void testDescuentoDocente() {
        assertEquals(0.20, docente.getDescuento(), 0.001);
    }

    @Test
    @DisplayName("Visitante tiene descuento cero")
    void testDescuentoVisitanteEsCero() {
        assertEquals(0.0, visitante.getDescuento(), 0.001);
    }

    // ──────────────────────────────────────────────────
    // tieneDescuento()
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("tieneDescuento() retorna true cuando el descuento es mayor a 0")
    void testTieneDescuentoTrue() {
        assertTrue(estudiante.tieneDescuento());
        assertTrue(docente.tieneDescuento());
        assertTrue(administrativo.tieneDescuento());
    }

    @Test
    @DisplayName("tieneDescuento() retorna false cuando el descuento es 0")
    void testTieneDescuentoFalse() {
        assertFalse(visitante.tieneDescuento());
    }

    // ──────────────────────────────────────────────────
    // Setters
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("setNombre actualiza el nombre correctamente")
    void testSetNombre() {
        estudiante.setNombre("María A. López");
        assertEquals("María A. López", estudiante.getNombre());
    }

    @Test
    @DisplayName("setDescuento actualiza el descuento correctamente")
    void testSetDescuento() {
        docente.setDescuento(0.25);
        assertEquals(0.25, docente.getDescuento(), 0.001);
    }

    @Test
    @DisplayName("setTipoUsuario cambia el tipo de usuario correctamente")
    void testSetTipoUsuario() {
        visitante.setTipoUsuario(TipoUsuario.ESTUDIANTE);
        assertEquals(TipoUsuario.ESTUDIANTE, visitante.getTipoUsuario());
    }

    // ──────────────────────────────────────────────────
    // Casos borde
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("Nombre no es null ni vacío")
    void testNombreNoNuloNoVacio() {
        assertNotNull(docente.getNombre());
        assertFalse(docente.getNombre().isBlank());
    }

    @Test
    @DisplayName("Identificación no es null ni vacía")
    void testIdentificacionNoNulaNoVacia() {
        assertNotNull(administrativo.getIdentificacion());
        assertFalse(administrativo.getIdentificacion().isBlank());
    }

    @Test
    @DisplayName("Descuento no puede ser negativo (validación de lógica)")
    void testDescuentoNoNegativo() {
        // Si el sistema lo permite, setDescuento con valor negativo
        // debería normalizarse a 0 o lanzar excepción
        assertThrows(IllegalArgumentException.class,
                () -> estudiante.setDescuento(-0.10));
    }

    @Test
    @DisplayName("Descuento no puede ser mayor a 1 (validación de lógica)")
    void testDescuentoNoMayorQueUno() {
        assertThrows(IllegalArgumentException.class,
                () -> docente.setDescuento(1.50));
    }

    @Test
    @DisplayName("Dos usuarios con misma identificación son objetos distintos")
    void testDosUsuariosMismaId() {
        Usuario otro = new Usuario("Copia", "1094111111",
                TipoUsuario.VISITANTE, 0.0);
        assertNotSame(estudiante, otro);
        assertEquals(estudiante.getIdentificacion(), otro.getIdentificacion());
    }
}