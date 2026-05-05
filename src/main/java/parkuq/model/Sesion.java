package parkuq.model;

import parkuq.model.enums.Rol;
import java.util.HashMap;
import java.util.Map;

public class Sesion {

    private String usuarioActivo;
    private Rol    rol;

    // Mapa: usuario → {clave, rol}
    private final Map<String, String> credenciales = new HashMap<>();
    private final Map<String, Rol>    roles        = new HashMap<>();

    // ── Gestión de credenciales ─────────────────────────────

    /**
     * Registra un usuario con su clave y rol en el sistema.
     */
    public void agregarCredencial(String usuario, String clave, Rol rol) {
        credenciales.put(usuario, clave);
        roles.put(usuario, rol);
    }

    // ── Autenticación ───────────────────────────────────────

    /**
     * Intenta iniciar sesión con el usuario y clave dados.
     * @return true si las credenciales son correctas, false si no.
     */
    public boolean iniciarSesion(String usuario, String clave) {
        if (usuario == null || clave == null ||
                usuario.isBlank() || clave.isBlank()) {
            return false;
        }
        String claveGuardada = credenciales.get(usuario);
        if (claveGuardada != null && claveGuardada.equals(clave)) {
            this.usuarioActivo = usuario;
            this.rol           = roles.get(usuario);
            return true;
        }
        return false;
    }

    /**
     * Cierra la sesión activa, limpiando el usuario y rol.
     */
    public void cerrarSesion() {
        this.usuarioActivo = null;
        this.rol           = null;
    }

    // ── Consultas de estado ─────────────────────────────────

    public boolean haySesionActiva() {
        return usuarioActivo != null;
    }

    public boolean esAdministrador() {
        return Rol.ADMINISTRADOR.equals(rol);
    }

    public boolean esOperador() {
        return Rol.OPERADOR.equals(rol);
    }

    // ── Getters ─────────────────────────────────────────────
    public String getUsuarioActivo() {
        return usuarioActivo;
    }

    public Rol getRol() {
        return rol;
    }
}