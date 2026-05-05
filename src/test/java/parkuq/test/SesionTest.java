package parkuq.test;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import parkuq.model.Sesion;
import parkuq.model.enums.Rol;

@DisplayName("Pruebas unitarias – Sesion")
class SesionTest {

    private Sesion sesion;

    @BeforeEach
    void setUp() {
        // Credenciales de prueba del sistema
        sesion = new Sesion();
        sesion.agregarCredencial("operador1",      "op123",    Rol.OPERADOR);
        sesion.agregarCredencial("administrador1", "admin456", Rol.ADMINISTRADOR);
    }

    // ──────────────────────────────────────────────────
    // Estado inicial
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("Al inicio no hay sesión activa")
    void testSinSesionInicial() {
        assertFalse(sesion.haySesionActiva());
    }

    @Test
    @DisplayName("Al inicio el usuario activo es null")
    void testUsuarioActivoInicialNull() {
        assertNull(sesion.getUsuarioActivo());
    }

    @Test
    @DisplayName("Al inicio el rol es null")
    void testRolInicialNull() {
        assertNull(sesion.getRol());
    }

    // ──────────────────────────────────────────────────
    // iniciarSesion()
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("Inicio de sesión exitoso con credenciales de operador")
    void testIniciarSesionOperadorExitoso() {
        boolean resultado = sesion.iniciarSesion("operador1", "op123");
        assertTrue(resultado);
    }

    @Test
    @DisplayName("Inicio de sesión exitoso con credenciales de administrador")
    void testIniciarSesionAdminExitoso() {
        boolean resultado = sesion.iniciarSesion("administrador1", "admin456");
        assertTrue(resultado);
    }

    @Test
    @DisplayName("Inicio de sesión fallido con contraseña incorrecta")
    void testIniciarSesionClaveIncorrecta() {
        boolean resultado = sesion.iniciarSesion("operador1", "claveWrong");
        assertFalse(resultado);
    }

    @Test
    @DisplayName("Inicio de sesión fallido con usuario inexistente")
    void testIniciarSesionUsuarioInexistente() {
        boolean resultado = sesion.iniciarSesion("fantasma", "1234");
        assertFalse(resultado);
    }

    @Test
    @DisplayName("Inicio de sesión fallido con ambos campos vacíos")
    void testIniciarSesionCamposVacios() {
        boolean resultado = sesion.iniciarSesion("", "");
        assertFalse(resultado);
    }

    // ──────────────────────────────────────────────────
    // Rol tras inicio de sesión
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("Rol asignado es OPERADOR tras login exitoso de operador")
    void testRolOperadorTrasLogin() {
        sesion.iniciarSesion("operador1", "op123");
        assertEquals(Rol.OPERADOR, sesion.getRol());
    }

    @Test
    @DisplayName("Rol asignado es ADMINISTRADOR tras login exitoso de admin")
    void testRolAdminTrasLogin() {
        sesion.iniciarSesion("administrador1", "admin456");
        assertEquals(Rol.ADMINISTRADOR, sesion.getRol());
    }

    @Test
    @DisplayName("Rol sigue siendo null tras login fallido")
    void testRolNullTrasLoginFallido() {
        sesion.iniciarSesion("operador1", "claveWrong");
        assertNull(sesion.getRol());
    }

    // ──────────────────────────────────────────────────
    // haySesionActiva()
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("haySesionActiva() retorna true tras login exitoso")
    void testHaySesionActivaTrasLoginExitoso() {
        sesion.iniciarSesion("operador1", "op123");
        assertTrue(sesion.haySesionActiva());
    }

    @Test
    @DisplayName("haySesionActiva() retorna false tras login fallido")
    void testHaySesionActivaFalseTrasLoginFallido() {
        sesion.iniciarSesion("operador1", "claveWrong");
        assertFalse(sesion.haySesionActiva());
    }

    // ──────────────────────────────────────────────────
    // esAdministrador() / esOperador()
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("esAdministrador() retorna true cuando el rol es ADMINISTRADOR")
    void testEsAdministradorTrue() {
        sesion.iniciarSesion("administrador1", "admin456");
        assertTrue(sesion.esAdministrador());
    }

    @Test
    @DisplayName("esAdministrador() retorna false cuando el rol es OPERADOR")
    void testEsAdministradorFalse() {
        sesion.iniciarSesion("operador1", "op123");
        assertFalse(sesion.esAdministrador());
    }

    @Test
    @DisplayName("esOperador() retorna true cuando el rol es OPERADOR")
    void testEsOperadorTrue() {
        sesion.iniciarSesion("operador1", "op123");
        assertTrue(sesion.esOperador());
    }

    @Test
    @DisplayName("esOperador() retorna false cuando el rol es ADMINISTRADOR")
    void testEsOperadorFalse() {
        sesion.iniciarSesion("administrador1", "admin456");
        assertFalse(sesion.esOperador());
    }

    // ──────────────────────────────────────────────────
    // cerrarSesion()
    // ──────────────────────────────────────────────────

    @Test
    @DisplayName("cerrarSesion() limpia el usuario activo")
    void testCerrarSesionLimpiaUsuario() {
        sesion.iniciarSesion("operador1", "op123");
        sesion.cerrarSesion();
        assertNull(sesion.getUsuarioActivo());
    }

    @Test
    @DisplayName("cerrarSesion() limpia el rol")
    void testCerrarSesionLimpiaRol() {
        sesion.iniciarSesion("operador1", "op123");
        sesion.cerrarSesion();
        assertNull(sesion.getRol());
    }

    @Test
    @DisplayName("haySesionActiva() es false tras cerrarSesion()")
    void testHaySesionActivaFalseTrasLogout() {
        sesion.iniciarSesion("operador1", "op123");
        sesion.cerrarSesion();
        assertFalse(sesion.haySesionActiva());
    }

    @Test
    @DisplayName("Se puede iniciar sesión nuevamente tras cerrar sesión")
    void testLoginTrasLogout() {
        sesion.iniciarSesion("operador1", "op123");
        sesion.cerrarSesion();
        boolean resultado = sesion.iniciarSesion("administrador1", "admin456");
        assertTrue(resultado);
        assertEquals(Rol.ADMINISTRADOR, sesion.getRol());
    }
}