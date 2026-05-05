package parkuq.view;

import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.*;
import javafx.stage.Stage;
import parkuq.model.Sesion;
import parkuq.model.enums.Rol;

public class LoginView {

    private final Stage stage;
    private final Sesion sesion;

    // Paleta de colores
    private static final String AZUL_OSCURO  = "#0D1B2A";
    private static final String AZUL_MEDIO   = "#1B3A5C";
    private static final String AZUL_ACENTO  = "#1E88E5";
    private static final String BLANCO       = "#F5F7FA";
    private static final String GRIS_TEXTO   = "#8A9BB0";
    private static final String ROJO_ERROR   = "#EF5350";

    public LoginView(Stage stage) {
        this.stage  = stage;
        this.sesion = new Sesion();
        // Credenciales predefinidas del sistema
        sesion.agregarCredencial("operador1",      "op123",    Rol.OPERADOR);
        sesion.agregarCredencial("administrador1", "admin456", Rol.ADMINISTRADOR);
    }

    public void show() {
        // ── Layout principal ───────────────────────────────
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + AZUL_OSCURO + ";");

        // Panel izquierdo (decorativo)
        VBox panelIzquierdo = crearPanelIzquierdo();
        root.setLeft(panelIzquierdo);

        // Panel derecho (formulario)
        VBox panelDerecho = crearPanelDerecho();
        root.setCenter(panelDerecho);

        Scene scene = new Scene(root, 820, 520);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    // ── Panel izquierdo ─────────────────────────────────────
    private VBox crearPanelIzquierdo() {
        VBox panel = new VBox(16);
        panel.setPrefWidth(340);
        panel.setPadding(new Insets(60, 40, 60, 50));
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setStyle("-fx-background-color: " + AZUL_MEDIO + ";");

        // Ícono / logo (P estilizada)
        Label logo = new Label("P");
        logo.setStyle(
                "-fx-font-size: 64px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + AZUL_ACENTO + ";" +
                        "-fx-font-family: 'Georgia';"
        );

        Label titulo = new Label("PARKUQ");
        titulo.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + BLANCO + ";" +
                        "-fx-font-family: 'Georgia';" +
                        "-fx-letter-spacing: 4px;"
        );

        Label subtitulo = new Label("Sistema de Gestión\nde Parqueadero");
        subtitulo.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: " + GRIS_TEXTO + ";" +
                        "-fx-line-spacing: 4px;"
        );

        // Separador
        Region sep = new Region();
        sep.setPrefHeight(1);
        sep.setPrefWidth(60);
        sep.setStyle("-fx-background-color: " + AZUL_ACENTO + "; -fx-opacity: 0.6;");
        VBox.setMargin(sep, new Insets(12, 0, 12, 0));

        // Info institucional
        Label inst = new Label("Universidad del Quindío\nParqueadero Central");
        inst.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + GRIS_TEXTO + ";" +
                        "-fx-line-spacing: 4px;"
        );

        panel.getChildren().addAll(logo, titulo, subtitulo, sep, inst);
        return panel;
    }

    // ── Panel derecho (formulario) ───────────────────────────
    private VBox crearPanelDerecho() {
        VBox panel = new VBox(20);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(60, 60, 60, 60));
        panel.setStyle("-fx-background-color: " + AZUL_OSCURO + ";");

        // Título
        Label lblBienvenida = new Label("Iniciar Sesión");
        lblBienvenida.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + BLANCO + ";" +
                        "-fx-font-family: 'Georgia';"
        );

        Label lblSub = new Label("Ingresa tus credenciales para continuar");
        lblSub.setStyle("-fx-font-size: 12px; -fx-text-fill: " + GRIS_TEXTO + ";");

        // Campo usuario
        Label lblUsuario = crearEtiqueta("Usuario");
        TextField txtUsuario = crearCampoTexto("Ej: operador1");

        // Campo contraseña
        Label lblClave = crearEtiqueta("Contraseña");
        PasswordField txtClave = crearCampoClave("••••••••");

        // Mensaje de error
        Label lblError = new Label("");
        lblError.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + ROJO_ERROR + ";"
        );
        lblError.setVisible(false);

        // Botón
        Button btnLogin = new Button("Ingresar al Sistema");
        btnLogin.setPrefWidth(340);
        btnLogin.setPrefHeight(44);
        btnLogin.setStyle(estiloBoton(false));
        btnLogin.setOnMouseEntered(e -> btnLogin.setStyle(estiloBoton(true)));
        btnLogin.setOnMouseExited(e  -> btnLogin.setStyle(estiloBoton(false)));

        // Acción del botón
        btnLogin.setOnAction(e -> {
            String usuario = txtUsuario.getText().trim();
            String clave   = txtClave.getText().trim();

            if (usuario.isEmpty() || clave.isEmpty()) {
                lblError.setText("Por favor completa todos los campos.");
                lblError.setVisible(true);
                return;
            }

            boolean ok = sesion.iniciarSesion(usuario, clave);
            if (ok) {
                lblError.setVisible(false);
                abrirMenuPrincipal();
            } else {
                lblError.setText("Usuario o contraseña incorrectos.");
                lblError.setVisible(true);
                txtClave.clear();
            }
        });

        // Enter en clave también dispara login
        txtClave.setOnAction(e -> btnLogin.fire());

        // Hint de usuarios disponibles (solo para demo)
        Label lblHint = new Label("Demo: operador1 / op123  |  administrador1 / admin456");
        lblHint.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-text-fill: " + GRIS_TEXTO + ";" +
                        "-fx-opacity: 0.6;"
        );

        panel.getChildren().addAll(
                lblBienvenida, lblSub,
                new VBox(6, lblUsuario, txtUsuario),
                new VBox(6, lblClave, txtClave),
                lblError,
                btnLogin,
                lblHint
        );
        return panel;
    }

    // ── Helpers de estilo ────────────────────────────────────
    private Label crearEtiqueta(String texto) {
        Label lbl = new Label(texto);
        lbl.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + GRIS_TEXTO + ";" +
                        "-fx-letter-spacing: 1px;"
        );
        return lbl;
    }

    private TextField crearCampoTexto(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setPrefHeight(42);
        tf.setPrefWidth(340);
        tf.setStyle(estiloCampo());
        return tf;
    }

    private PasswordField crearCampoClave(String prompt) {
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        pf.setPrefHeight(42);
        pf.setPrefWidth(340);
        pf.setStyle(estiloCampo());
        return pf;
    }

    private String estiloCampo() {
        return
                "-fx-background-color: " + AZUL_MEDIO + ";" +
                        "-fx-border-color: #2A4A6E;" +
                        "-fx-border-radius: 6px;" +
                        "-fx-background-radius: 6px;" +
                        "-fx-text-fill: " + BLANCO + ";" +
                        "-fx-prompt-text-fill: " + GRIS_TEXTO + ";" +
                        "-fx-padding: 0 14px;" +
                        "-fx-font-size: 13px;";
    }

    private String estiloBoton(boolean hover) {
        String bg = hover ? "#1565C0" : AZUL_ACENTO;
        return
                "-fx-background-color: " + bg + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 10px 0;";
    }

    private void abrirMenuPrincipal() {
        MenuPrincipalView menu = new MenuPrincipalView(stage, sesion);
        menu.show();
    }
}