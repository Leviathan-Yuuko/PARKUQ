package parkuq.view;

import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import parkuq.model.*;
import parkuq.model.enums.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MenuPrincipalView {

    private final Stage  stage;
    private final Sesion sesion;
    private final Parqueadero parqueadero;

    // Colores
    private static final String AZUL_OSCURO = "#0D1B2A";
    private static final String AZUL_MEDIO  = "#1B3A5C";
    private static final String AZUL_ACENTO = "#1E88E5";
    private static final String BLANCO      = "#F5F7FA";
    private static final String GRIS_TEXTO  = "#8A9BB0";
    private static final String VERDE       = "#43A047";
    private static final String ROJO        = "#EF5350";
    private static final String AMARILLO    = "#FFA726";

    // Área de contenido central
    private StackPane contenidoCentral;

    public MenuPrincipalView(Stage stage, Sesion sesion) {
        this.stage       = stage;
        this.sesion      = sesion;
        this.parqueadero = inicializarParqueadero();
    }

    public void show() {
        stage.setResizable(true);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + AZUL_OSCURO + ";");

        // Barra lateral izquierda
        VBox sidebar = crearSidebar();
        root.setLeft(sidebar);

        // Cabecera superior
        HBox header = crearHeader();
        root.setTop(header);

        // Contenido central (cambia según menú)
        contenidoCentral = new StackPane();
        contenidoCentral.setStyle("-fx-background-color: #0F2030;");
        contenidoCentral.setPadding(new Insets(30));
        root.setCenter(contenidoCentral);

        // Mostrar dashboard por defecto
        mostrarDashboard();

        Scene scene = new Scene(root, 1100, 680);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    // ── Header ──────────────────────────────────────────────
    private HBox crearHeader() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 24, 14, 24));
        header.setSpacing(12);
        header.setStyle(
                "-fx-background-color: " + AZUL_MEDIO + ";" +
                        "-fx-border-color: #1E3A56;" +
                        "-fx-border-width: 0 0 1 0;"
        );

        Label lblTitulo = new Label("PARKUQ");
        lblTitulo.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + BLANCO + ";" +
                        "-fx-font-family: 'Georgia';"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Rol e info de usuario
        String rolTexto = sesion.esAdministrador() ? "Administrador" : "Operador";
        Label lblRol = new Label("● " + sesion.getUsuarioActivo() + "  |  " + rolTexto);
        lblRol.setStyle("-fx-font-size: 12px; -fx-text-fill: " + GRIS_TEXTO + ";");

        // Botón cerrar sesión
        Button btnLogout = new Button("Cerrar sesión");
        btnLogout.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: " + ROJO + ";" +
                        "-fx-font-size: 12px;" +
                        "-fx-cursor: hand;" +
                        "-fx-border-color: " + ROJO + ";" +
                        "-fx-border-radius: 4px;" +
                        "-fx-padding: 4px 10px;"
        );
        btnLogout.setOnAction(e -> cerrarSesion());

        header.getChildren().addAll(lblTitulo, spacer, lblRol, btnLogout);
        return header;
    }

    // ── Sidebar ─────────────────────────────────────────────
    private VBox crearSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.setPrefWidth(220);
        sidebar.setPadding(new Insets(24, 12, 24, 12));
        sidebar.setStyle("-fx-background-color: " + AZUL_OSCURO + ";");

        Label lblMenu = new Label("MENÚ");
        lblMenu.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + GRIS_TEXTO + ";" +
                        "-fx-padding: 0 0 8 8;"
        );

        // Opciones comunes
        Button btnDashboard = crearOpcionMenu("📊  Dashboard",        true);
        Button btnIngreso   = crearOpcionMenu("🚗  Registrar Ingreso", false);
        Button btnSalida    = crearOpcionMenu("🚪  Registrar Salida",  false);
        Button btnVehiculos = crearOpcionMenu("🔍  Vehículos Dentro",  false);
        Button btnEspacios  = crearOpcionMenu("🅿   Espacios",          false);
        Button btnReportes  = crearOpcionMenu("📈  Reportes",          false);

        sidebar.getChildren().addAll(
                lblMenu, btnDashboard, btnIngreso, btnSalida,
                btnVehiculos, btnEspacios, btnReportes
        );

        // Opciones solo para administrador
        if (sesion.esAdministrador()) {
            Label lblAdmin = new Label("ADMINISTRACIÓN");
            lblAdmin.setStyle(
                    "-fx-font-size: 10px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: " + GRIS_TEXTO + ";" +
                            "-fx-padding: 16 0 8 8;"
            );
            Button btnUsuarios = crearOpcionMenu("👤  Usuarios",  false);
            Button btnTarifas  = crearOpcionMenu("💲  Tarifas",   false);

            btnUsuarios.setOnAction(e -> mostrarGestionUsuarios());
            btnTarifas.setOnAction(e  -> mostrarGestionTarifas());
            sidebar.getChildren().addAll(lblAdmin, btnUsuarios, btnTarifas);
        }

        // Acciones
        btnDashboard.setOnAction(e -> mostrarDashboard());
        btnIngreso.setOnAction(e   -> mostrarRegistrarIngreso());
        btnSalida.setOnAction(e    -> mostrarRegistrarSalida());
        btnVehiculos.setOnAction(e -> mostrarVehiculosDentro());
        btnEspacios.setOnAction(e  -> mostrarEspacios());
        btnReportes.setOnAction(e  -> mostrarReportes());

        return sidebar;
    }

    private Button crearOpcionMenu(String texto, boolean activo) {
        Button btn = new Button(texto);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(10, 14, 10, 14));
        btn.setStyle(estiloMenuBtn(activo));
        btn.setOnMouseEntered(e -> btn.setStyle(estiloMenuBtn(true)));
        btn.setOnMouseExited(e  -> btn.setStyle(estiloMenuBtn(false)));
        return btn;
    }

    private String estiloMenuBtn(boolean activo) {
        String bg = activo ? AZUL_MEDIO : "transparent";
        String fg = activo ? BLANCO : GRIS_TEXTO;
        return
                "-fx-background-color: " + bg + ";" +
                        "-fx-text-fill: " + fg + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-background-radius: 6px;" +
                        "-fx-cursor: hand;";
    }

    // ══════════════════════════════════════════════════════════
    // DASHBOARD
    // ══════════════════════════════════════════════════════════
    private void mostrarDashboard() {
        VBox contenido = new VBox(24);
        contenido.setPadding(new Insets(10));

        Label titulo = crearTituloSeccion("Dashboard");

        // Tarjetas de resumen
        HBox tarjetas = new HBox(16);
        tarjetas.setAlignment(Pos.CENTER_LEFT);

        int vehiculosDentro   = parqueadero.getVehiculosDentro().size();
        int espaciosDisp      = parqueadero.getEspaciosDisponibles().size();
        int totalEspacios     = parqueadero.getEspacios().size();
        int vehiculosDelDia   = parqueadero.totalVehiculosDelDia();

        tarjetas.getChildren().addAll(
                crearTarjeta("Vehículos dentro",    String.valueOf(vehiculosDentro),   AZUL_ACENTO),
                crearTarjeta("Espacios disponibles", espaciosDisp + " / " + totalEspacios, VERDE),
                crearTarjeta("Vehículos hoy",        String.valueOf(vehiculosDelDia),   AMARILLO),
                crearTarjeta("Ingresos del día",
                        "$" + String.format("%.0f", parqueadero.ingresosGenerados()), "#AB47BC")
        );

        // Tabla de vehículos actuales
        Label lblTabla = new Label("Vehículos actualmente en el parqueadero");
        lblTabla.setStyle("-fx-font-size: 14px; -fx-text-fill: " + BLANCO + "; -fx-font-weight: bold;");

        TableView<Vehiculo> tabla = crearTablaVehiculos();
        tabla.setPrefHeight(300);

        contenido.getChildren().addAll(titulo, tarjetas, lblTabla, tabla);
        setContenido(contenido);
    }

    // ══════════════════════════════════════════════════════════
    // REGISTRAR INGRESO
    // ══════════════════════════════════════════════════════════
    private void mostrarRegistrarIngreso() {
        VBox contenido = new VBox(20);
        contenido.setPadding(new Insets(10));
        contenido.setMaxWidth(500);

        Label titulo = crearTituloSeccion("Registrar Ingreso");

        // Campos
        TextField txtPlaca     = crearField("Placa del vehículo (Ej: ABC123)");
        TextField txtConductor = crearField("Nombre del conductor");
        TextField txtId        = crearField("Identificación del conductor");

        ComboBox<TipoVehiculo> cmbTipo = new ComboBox<>();
        cmbTipo.getItems().addAll(TipoVehiculo.values());
        cmbTipo.setPromptText("Tipo de vehículo");
        cmbTipo.setStyle(estiloCombo());
        cmbTipo.setMaxWidth(Double.MAX_VALUE);

        Label lblMsg = crearLabelMensaje();

        Button btnRegistrar = crearBotonPrimario("Registrar Ingreso");
        btnRegistrar.setOnAction(e -> {
            try {
                String placa    = txtPlaca.getText().trim().toUpperCase();
                String cond     = txtConductor.getText().trim();
                String id       = txtId.getText().trim();
                TipoVehiculo tv = cmbTipo.getValue();

                if (placa.isEmpty() || cond.isEmpty() || id.isEmpty() || tv == null)
                    throw new Exception("Por favor completa todos los campos.");

                parqueadero.registrarIngreso(placa, tv, cond, id);

                lblMsg.setStyle(estiloMsg(true));
                lblMsg.setText("✔  Vehículo " + placa + " ingresado correctamente.");
                txtPlaca.clear(); txtConductor.clear(); txtId.clear();
                cmbTipo.setValue(null);

            } catch (Exception ex) {
                lblMsg.setStyle(estiloMsg(false));
                lblMsg.setText("✖  " + ex.getMessage());
            }
            lblMsg.setVisible(true);
        });

        contenido.getChildren().addAll(
                titulo,
                crearLabel("Placa"),     txtPlaca,
                crearLabel("Conductor"), txtConductor,
                crearLabel("Identificación"), txtId,
                crearLabel("Tipo de vehículo"), cmbTipo,
                lblMsg,
                btnRegistrar
        );
        setContenido(contenido);
    }

    // ══════════════════════════════════════════════════════════
    // REGISTRAR SALIDA
    // ══════════════════════════════════════════════════════════
    private void mostrarRegistrarSalida() {
        VBox contenido = new VBox(20);
        contenido.setPadding(new Insets(10));
        contenido.setMaxWidth(500);

        Label titulo = crearTituloSeccion("Registrar Salida");

        TextField txtPlaca = crearField("Placa del vehículo (Ej: ABC123)");
        Label lblMsg       = crearLabelMensaje();

        // Resultado de la salida
        VBox resultado = new VBox(10);
        resultado.setVisible(false);
        resultado.setStyle(
                "-fx-background-color: " + AZUL_MEDIO + ";" +
                        "-fx-background-radius: 8px;" +
                        "-fx-padding: 16px;"
        );
        Label lblResPlaca   = new Label();
        Label lblResTiempo  = new Label();
        Label lblResTotal   = new Label();
        for (Label l : new Label[]{lblResPlaca, lblResTiempo, lblResTotal}) {
            l.setStyle("-fx-text-fill: " + BLANCO + "; -fx-font-size: 13px;");
        }
        lblResTotal.setStyle("-fx-text-fill: " + VERDE + "; -fx-font-size: 18px; -fx-font-weight: bold;");
        resultado.getChildren().addAll(lblResPlaca, lblResTiempo, lblResTotal);

        Button btnSalida = crearBotonPrimario("Registrar Salida");
        btnSalida.setOnAction(e -> {
            try {
                String placa = txtPlaca.getText().trim().toUpperCase();
                if (placa.isEmpty()) throw new Exception("Ingresa la placa del vehículo.");

                // Buscar hora de ingreso antes de sacar
                Vehiculo v = parqueadero.getVehiculosDentro().stream()
                        .filter(veh -> veh.getPlaca().equals(placa))
                        .findFirst()
                        .orElseThrow(() -> new Exception("Vehículo con placa " + placa + " no está dentro."));

                long minutos = java.time.temporal.ChronoUnit.MINUTES.between(
                        v.getHoraIngreso(), LocalDateTime.now());
                double total = parqueadero.registrarSalida(placa);

                lblMsg.setStyle(estiloMsg(true));
                lblMsg.setText("✔  Salida registrada correctamente.");
                lblMsg.setVisible(true);

                lblResPlaca.setText("Vehículo: " + placa + "  |  " + v.getTipoVehiculo());
                lblResTiempo.setText("Tiempo estacionado: " + minutos + " minutos");
                lblResTotal.setText("Total a pagar: $" + String.format("%.0f", total));
                resultado.setVisible(true);
                txtPlaca.clear();

            } catch (Exception ex) {
                lblMsg.setStyle(estiloMsg(false));
                lblMsg.setText("✖  " + ex.getMessage());
                lblMsg.setVisible(true);
                resultado.setVisible(false);
            }
        });

        contenido.getChildren().addAll(
                titulo,
                crearLabel("Placa del vehículo"), txtPlaca,
                btnSalida,
                lblMsg,
                resultado
        );
        setContenido(contenido);
    }

    // ══════════════════════════════════════════════════════════
    // VEHÍCULOS DENTRO
    // ══════════════════════════════════════════════════════════
    private void mostrarVehiculosDentro() {
        VBox contenido = new VBox(16);
        contenido.setPadding(new Insets(10));

        Label titulo = crearTituloSeccion("Vehículos en el Parqueadero");

        TableView<Vehiculo> tabla = crearTablaVehiculos();
        VBox.setVgrow(tabla, Priority.ALWAYS);

        Label lblTotal = new Label("Total: " + parqueadero.getVehiculosDentro().size() + " vehículo(s)");
        lblTotal.setStyle("-fx-font-size: 12px; -fx-text-fill: " + GRIS_TEXTO + ";");

        contenido.getChildren().addAll(titulo, tabla, lblTotal);
        setContenido(contenido);
    }

    // ══════════════════════════════════════════════════════════
    // ESPACIOS
    // ══════════════════════════════════════════════════════════
    private void mostrarEspacios() {
        VBox contenido = new VBox(16);
        contenido.setPadding(new Insets(10));

        Label titulo = crearTituloSeccion("Estado de Espacios");

        TableView<EspacioParqueadero> tabla = new TableView<>();
        tabla.setStyle(estiloTabla());

        TableColumn<EspacioParqueadero, String> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getCodigo()));
        colCodigo.setPrefWidth(120);

        TableColumn<EspacioParqueadero, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getTipoEspacio().name()));
        colTipo.setPrefWidth(140);

        TableColumn<EspacioParqueadero, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getEstado().name()));
        colEstado.setPrefWidth(180);

        TableColumn<EspacioParqueadero, String> colPlaca = new TableColumn<>("Placa asignada");
        colPlaca.setCellValueFactory(d -> {
            Vehiculo v = d.getValue().getVehiculoAsignado();
            return new javafx.beans.property.SimpleStringProperty(v != null ? v.getPlaca() : "—");
        });
        colPlaca.setPrefWidth(160);

        tabla.getColumns().addAll(colCodigo, colTipo, colEstado, colPlaca);
        tabla.getItems().addAll(parqueadero.getEspacios());
        tabla.setPrefHeight(400);

        contenido.getChildren().addAll(titulo, tabla);
        setContenido(contenido);
    }

    // ══════════════════════════════════════════════════════════
    // REPORTES
    // ══════════════════════════════════════════════════════════
    private void mostrarReportes() {
        VBox contenido = new VBox(16);
        contenido.setPadding(new Insets(10));

        Label titulo = crearTituloSeccion("Reportes del Día");

        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        Label lblFecha = new Label("Generado: " + fecha);
        lblFecha.setStyle("-fx-font-size: 11px; -fx-text-fill: " + GRIS_TEXTO + ";");

        VBox cards = new VBox(12);
        cards.getChildren().addAll(
                crearCardReporte("Total vehículos ingresados hoy",
                        String.valueOf(parqueadero.totalVehiculosDelDia())),
                crearCardReporte("Ingresos generados",
                        "$" + String.format("%.0f", parqueadero.ingresosGenerados())),
                crearCardReporte("Vehículos actualmente dentro",
                        String.valueOf(parqueadero.getVehiculosDentro().size())),
                crearCardReporte("Espacios disponibles",
                        parqueadero.getEspaciosDisponibles().size() + " de " +
                                parqueadero.getEspacios().size())
        );

        contenido.getChildren().addAll(titulo, lblFecha, cards);
        setContenido(contenido);
    }

    // ══════════════════════════════════════════════════════════
    // GESTIÓN USUARIOS (solo admin)
    // ══════════════════════════════════════════════════════════
    private void mostrarGestionUsuarios() {
        VBox contenido = new VBox(20);
        contenido.setPadding(new Insets(10));
        contenido.setMaxWidth(560);

        Label titulo = crearTituloSeccion("Gestión de Usuarios Autorizados");

        TextField txtNombre = crearField("Nombre completo");
        TextField txtId     = crearField("Número de identificación");

        ComboBox<TipoUsuario> cmbTipo = new ComboBox<>();
        cmbTipo.getItems().addAll(TipoUsuario.values());
        cmbTipo.setPromptText("Tipo de usuario");
        cmbTipo.setStyle(estiloCombo());
        cmbTipo.setMaxWidth(Double.MAX_VALUE);

        TextField txtDesc = crearField("Descuento (0.0 a 1.0, ej: 0.20)");
        Label lblMsg      = crearLabelMensaje();

        Button btnGuardar = crearBotonPrimario("Registrar Usuario");
        btnGuardar.setOnAction(e -> {
            try {
                String nombre = txtNombre.getText().trim();
                String id     = txtId.getText().trim();
                TipoUsuario tipo = cmbTipo.getValue();
                double desc  = Double.parseDouble(txtDesc.getText().trim());

                if (nombre.isEmpty() || id.isEmpty() || tipo == null)
                    throw new Exception("Completa todos los campos.");
                if (desc < 0 || desc > 1)
                    throw new Exception("El descuento debe estar entre 0.0 y 1.0.");

                parqueadero.registrarUsuario(new Usuario(nombre, id, tipo, desc));
                lblMsg.setStyle(estiloMsg(true));
                lblMsg.setText("✔  Usuario registrado correctamente.");
                txtNombre.clear(); txtId.clear(); txtDesc.clear(); cmbTipo.setValue(null);
            } catch (NumberFormatException ex) {
                lblMsg.setStyle(estiloMsg(false));
                lblMsg.setText("✖  El descuento debe ser un número (Ej: 0.20).");
            } catch (Exception ex) {
                lblMsg.setStyle(estiloMsg(false));
                lblMsg.setText("✖  " + ex.getMessage());
            }
            lblMsg.setVisible(true);
        });

        contenido.getChildren().addAll(
                titulo,
                crearLabel("Nombre"),      txtNombre,
                crearLabel("Identificación"), txtId,
                crearLabel("Tipo"),        cmbTipo,
                crearLabel("Descuento"),   txtDesc,
                lblMsg, btnGuardar
        );
        setContenido(contenido);
    }

    // ══════════════════════════════════════════════════════════
    // GESTIÓN TARIFAS (solo admin)
    // ══════════════════════════════════════════════════════════
    private void mostrarGestionTarifas() {
        VBox contenido = new VBox(20);
        contenido.setPadding(new Insets(10));
        contenido.setMaxWidth(560);

        Label titulo = crearTituloSeccion("Gestión de Tarifas");

        ComboBox<TipoVehiculo> cmbTipo = new ComboBox<>();
        cmbTipo.getItems().addAll(TipoVehiculo.values());
        cmbTipo.setPromptText("Tipo de vehículo");
        cmbTipo.setStyle(estiloCombo());
        cmbTipo.setMaxWidth(Double.MAX_VALUE);

        TextField txtValor = crearField("Valor por hora (Ej: 5000)");
        Label lblMsg       = crearLabelMensaje();

        Button btnGuardar = crearBotonPrimario("Guardar Tarifa");
        btnGuardar.setOnAction(e -> {
            try {
                TipoVehiculo tipo = cmbTipo.getValue();
                double valor = Double.parseDouble(txtValor.getText().trim());
                if (tipo == null) throw new Exception("Selecciona el tipo de vehículo.");
                if (valor <= 0)   throw new Exception("El valor debe ser mayor a 0.");

                parqueadero.agregarTarifa(new Tarifa(tipo, valor, 0.0));
                lblMsg.setStyle(estiloMsg(true));
                lblMsg.setText("✔  Tarifa guardada: " + tipo + " = $" + String.format("%.0f", valor) + "/hora");
                cmbTipo.setValue(null); txtValor.clear();
            } catch (NumberFormatException ex) {
                lblMsg.setStyle(estiloMsg(false));
                lblMsg.setText("✖  El valor debe ser numérico (Ej: 5000).");
            } catch (Exception ex) {
                lblMsg.setStyle(estiloMsg(false));
                lblMsg.setText("✖  " + ex.getMessage());
            }
            lblMsg.setVisible(true);
        });

        // Lista de tarifas actuales
        Label lblActuales = new Label("Tarifas configuradas:");
        lblActuales.setStyle("-fx-text-fill: " + GRIS_TEXTO + "; -fx-font-size: 12px;");

        VBox listaTarifas = new VBox(6);
        for (Tarifa t : parqueadero.getTarifas()) {
            Label l = new Label("• " + t.getTipoVehiculo() + ":  $" +
                    String.format("%.0f", t.getValorPorHora()) + " / hora");
            l.setStyle("-fx-text-fill: " + BLANCO + "; -fx-font-size: 13px;");
            listaTarifas.getChildren().add(l);
        }

        contenido.getChildren().addAll(
                titulo,
                crearLabel("Tipo de vehículo"), cmbTipo,
                crearLabel("Valor por hora ($)"), txtValor,
                lblMsg, btnGuardar,
                lblActuales, listaTarifas
        );
        setContenido(contenido);
    }

    // ══════════════════════════════════════════════════════════
    // HELPERS UI
    // ══════════════════════════════════════════════════════════
    private TableView<Vehiculo> crearTablaVehiculos() {
        TableView<Vehiculo> tabla = new TableView<>();
        tabla.setStyle(estiloTabla());

        TableColumn<Vehiculo, String> colPlaca = new TableColumn<>("Placa");
        colPlaca.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getPlaca()));
        colPlaca.setPrefWidth(100);

        TableColumn<Vehiculo, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getTipoVehiculo().name()));
        colTipo.setPrefWidth(120);

        TableColumn<Vehiculo, String> colConductor = new TableColumn<>("Conductor");
        colConductor.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getNombreConductor()));
        colConductor.setPrefWidth(180);

        TableColumn<Vehiculo, String> colEspacio = new TableColumn<>("Espacio");
        colEspacio.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(d.getValue().getEspacioAsignado()));
        colEspacio.setPrefWidth(90);

        TableColumn<Vehiculo, String> colHora = new TableColumn<>("Hora ingreso");
        colHora.setCellValueFactory(d -> {
            String hora = d.getValue().getHoraIngreso()
                    .format(DateTimeFormatter.ofPattern("HH:mm"));
            return new javafx.beans.property.SimpleStringProperty(hora);
        });
        colHora.setPrefWidth(110);

        tabla.getColumns().addAll(colPlaca, colTipo, colConductor, colEspacio, colHora);
        tabla.getItems().addAll(parqueadero.getVehiculosDentro());
        return tabla;
    }

    private VBox crearTarjeta(String titulo, String valor, String color) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(16, 20, 16, 20));
        card.setPrefWidth(180);
        card.setStyle(
                "-fx-background-color: " + AZUL_MEDIO + ";" +
                        "-fx-background-radius: 10px;" +
                        "-fx-border-color: " + color + ";" +
                        "-fx-border-width: 0 0 0 4px;" +
                        "-fx-border-radius: 0 10px 10px 0;"
        );
        Label lTitulo = new Label(titulo);
        lTitulo.setStyle("-fx-font-size: 11px; -fx-text-fill: " + GRIS_TEXTO + ";");
        Label lValor = new Label(valor);
        lValor.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        card.getChildren().addAll(lTitulo, lValor);
        return card;
    }

    private HBox crearCardReporte(String etiqueta, String valor) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(14, 20, 14, 20));
        row.setStyle(
                "-fx-background-color: " + AZUL_MEDIO + ";" +
                        "-fx-background-radius: 8px;"
        );
        Label lEtiq = new Label(etiqueta);
        lEtiq.setStyle("-fx-text-fill: " + GRIS_TEXTO + "; -fx-font-size: 13px;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label lVal = new Label(valor);
        lVal.setStyle("-fx-text-fill: " + BLANCO + "; -fx-font-size: 15px; -fx-font-weight: bold;");
        row.getChildren().addAll(lEtiq, spacer, lVal);
        return row;
    }

    private Label crearTituloSeccion(String texto) {
        Label lbl = new Label(texto);
        lbl.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + BLANCO + ";" +
                        "-fx-font-family: 'Georgia';" +
                        "-fx-padding: 0 0 8 0;"
        );
        return lbl;
    }

    private Label crearLabel(String texto) {
        Label lbl = new Label(texto);
        lbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold;" +
                "-fx-text-fill: " + GRIS_TEXTO + ";");
        return lbl;
    }

    private TextField crearField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setPrefHeight(40);
        tf.setMaxWidth(Double.MAX_VALUE);
        tf.setStyle(
                "-fx-background-color: " + AZUL_MEDIO + ";" +
                        "-fx-border-color: #2A4A6E;" +
                        "-fx-border-radius: 6px;" +
                        "-fx-background-radius: 6px;" +
                        "-fx-text-fill: " + BLANCO + ";" +
                        "-fx-prompt-text-fill: " + GRIS_TEXTO + ";" +
                        "-fx-padding: 0 12px;" +
                        "-fx-font-size: 13px;"
        );
        return tf;
    }

    private Button crearBotonPrimario(String texto) {
        Button btn = new Button(texto);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setPrefHeight(42);
        btn.setStyle(
                "-fx-background-color: " + AZUL_ACENTO + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8px;" +
                        "-fx-cursor: hand;"
        );
        return btn;
    }

    private Label crearLabelMensaje() {
        Label lbl = new Label();
        lbl.setVisible(false);
        lbl.setWrapText(true);
        lbl.setStyle("-fx-font-size: 12px;");
        return lbl;
    }

    private String estiloMsg(boolean exito) {
        return "-fx-font-size: 12px; -fx-text-fill: " + (exito ? VERDE : ROJO) + ";";
    }

    private String estiloTabla() {
        return
                "-fx-background-color: " + AZUL_OSCURO + ";" +
                        "-fx-text-fill: " + BLANCO + ";" +
                        "-fx-table-cell-border-color: #1E3A56;";
    }

    private String estiloCombo() {
        return
                "-fx-background-color: " + AZUL_MEDIO + ";" +
                        "-fx-text-fill: " + BLANCO + ";" +
                        "-fx-prompt-text-fill: " + GRIS_TEXTO + ";" +
                        "-fx-border-color: #2A4A6E;" +
                        "-fx-border-radius: 6px;" +
                        "-fx-background-radius: 6px;";
    }

    private void setContenido(javafx.scene.Node nodo) {
        contenidoCentral.getChildren().setAll(nodo);
        StackPane.setAlignment(nodo, Pos.TOP_LEFT);
    }

    private void cerrarSesion() {
        sesion.cerrarSesion();
        stage.setResizable(false);
        new LoginView(stage).show();
    }

    // ══════════════════════════════════════════════════════════
    // DATOS INICIALES DE DEMO
    // ══════════════════════════════════════════════════════════
    private Parqueadero inicializarParqueadero() {
        Parqueadero p = new Parqueadero();
        // Espacios
        p.agregarEspacio(new EspacioParqueadero("A01", TipoEspacio.CARRO));
        p.agregarEspacio(new EspacioParqueadero("A02", TipoEspacio.CARRO));
        p.agregarEspacio(new EspacioParqueadero("A03", TipoEspacio.CARRO));
        p.agregarEspacio(new EspacioParqueadero("B01", TipoEspacio.MOTOCICLETA));
        p.agregarEspacio(new EspacioParqueadero("B02", TipoEspacio.MOTOCICLETA));
        p.agregarEspacio(new EspacioParqueadero("C01", TipoEspacio.BICICLETA));
        p.agregarEspacio(new EspacioParqueadero("C02", TipoEspacio.BICICLETA));
        // Tarifas
        p.agregarTarifa(new Tarifa(TipoVehiculo.CARRO,       5000.0, 0.0));
        p.agregarTarifa(new Tarifa(TipoVehiculo.MOTOCICLETA, 3000.0, 0.0));
        p.agregarTarifa(new Tarifa(TipoVehiculo.BICICLETA,   1000.0, 0.0));
        // Usuario autorizado de ejemplo
        p.registrarUsuario(new Usuario("Prof. García", "1094000001",
                TipoUsuario.DOCENTE, 0.20));
        return p;
    }
}