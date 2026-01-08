package app;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import javafx.scene.layout.HBox;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ListaGarantiasController {

    @FXML private TableView<GarantiaDTO> tablaGarantias;
    @FXML private TableColumn<GarantiaDTO, String> colFactura;
    @FXML private TableColumn<GarantiaDTO, String> colCliente;
    @FXML private TableColumn<GarantiaDTO, String> colProducto;
    @FXML private TableColumn<GarantiaDTO, String> colEstado;
    @FXML private TableColumn<GarantiaDTO, String> colTecnico;
    @FXML private TableColumn<GarantiaDTO, String> colAcciones;
    @FXML private TableColumn<GarantiaDTO, String> colFechaResolucion;
    private MongoService mongoService;
    private OdooService odooService;

    @FXML
    public void initialize() {
        System.out.println("=== INICIALIZANDO LISTA DE GARANTÍAS ===");
        configurarTabla();
    }

    private void configurarTabla() {
        colFactura.setCellValueFactory(new PropertyValueFactory<>("numeroFactura"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));
        colProducto.setCellValueFactory(new PropertyValueFactory<>("producto"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colTecnico.setCellValueFactory(new PropertyValueFactory<>("tecnicoAsignado"));
        colFechaResolucion.setCellValueFactory(new PropertyValueFactory<>("fechaResolucionFormateada")); // NUEVO

        // Aplicar estilo condicional a la columna estado
        colEstado.setCellFactory(column -> new TableCell<GarantiaDTO, String>() {
            @Override
            protected void updateItem(String estado, boolean empty) {
                super.updateItem(estado, empty);

                if (empty || estado == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(estado);

                    switch (estado.toUpperCase()) {
                        case "PENDIENTE":
                            setStyle("-fx-text-fill: #d35400; -fx-font-weight: bold; " +
                                    "-fx-background-color: #fdebd0; -fx-background-radius: 10px; " +
                                    "-fx-padding: 3px 8px;");
                            break;
                        case "EN PROCESO":
                            setStyle("-fx-text-fill: #2980b9; -fx-font-weight: bold; " +
                                    "-fx-background-color: #d6eaf8; -fx-background-radius: 10px; " +
                                    "-fx-padding: 3px 8px;");
                            break;
                        case "RESUELTO":
                            setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; " +
                                    "-fx-background-color: #d5f4e6; -fx-background-radius: 10px; " +
                                    "-fx-padding: 3px 8px;");
                            break;
                        case "RECHAZADO":
                            setStyle("-fx-text-fill: #c0392b; -fx-font-weight: bold; " +
                                    "-fx-background-color: #fadbd8; -fx-background-radius: 10px; " +
                                    "-fx-padding: 3px 8px;");
                            break;
                        default:
                            setStyle("-fx-font-weight: bold;");
                    }
                }
            }
        });



        // Configurar columna de acciones
        colAcciones.setCellFactory(param -> new TableCell<GarantiaDTO, String>() {
            private final Button btnCambiarEstado = new Button("📝 Cambiar");
            private final Button btnVerDetalles = new Button("👁️ Ver");
            private final HBox pane = new HBox(5, btnCambiarEstado, btnVerDetalles);

            {
                btnCambiarEstado.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
                btnVerDetalles.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-weight: bold;");

                btnCambiarEstado.setOnAction(event -> {
                    GarantiaDTO garantia = getTableView().getItems().get(getIndex());
                    cambiarEstadoGarantia(garantia);
                });

                btnVerDetalles.setOnAction(event -> {
                    GarantiaDTO garantia = getTableView().getItems().get(getIndex());
                    mostrarDetallesGarantia(garantia);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });

        System.out.println("Columnas configuradas");
        tablaGarantias.setPlaceholder(new Label("Cargando garantías..."));
    }

    private void cambiarEstadoGarantia(GarantiaDTO garantia) {
        try {
            ChoiceDialog<String> dialog = new ChoiceDialog<>(
                    garantia.getEstado(),
                    "PENDIENTE", "EN PROCESO", "RESUELTO", "RECHAZADO"
            );

            dialog.setTitle("📋 Cambiar Estado de Garantía");
            dialog.setHeaderText("Gestión de estado para garantía:");
            dialog.setContentText(
                    "Factura: " + garantia.getNumeroFactura() + "\n" +
                            "Producto: " + garantia.getProducto() + "\n" +
                            "Cliente: " + garantia.getCliente() + "\n" +
                            "Estado actual: " + garantia.getEstado() + "\n\n" +
                            "Seleccione el nuevo estado:"
            );

            Optional<String> resultado = dialog.showAndWait();

            if (resultado.isPresent()) {
                String nuevoEstado = resultado.get();
                String estadoAnterior = garantia.getEstado();

                if (nuevoEstado.equals(estadoAnterior)) {
                    mostrarAlerta("Sin cambios",
                            "La garantía ya tiene el estado: " + estadoAnterior);
                    return;
                }

                // Confirmar cambios importantes
                if ("RECHAZADO".equalsIgnoreCase(nuevoEstado)) {
                    Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
                    confirmacion.setTitle("⚠️ Confirmar rechazo");
                    confirmacion.setHeaderText("¿Está seguro de rechazar esta garantía?");
                    confirmacion.setContentText("Esta acción no se puede deshacer fácilmente.");

                    if (confirmacion.showAndWait().get() != ButtonType.OK) {
                        return;
                    }
                }

                // Actualizar en MongoDB
                mongoService.actualizarEstadoGarantia(garantia.getNumeroFactura(), nuevoEstado);

                // Registrar cambio en Odoo
                if (odooService != null) {
                    registrarCambioEstadoEnOdoo(garantia, estadoAnterior, nuevoEstado);
                }

                // Actualizar objeto local y tabla
                garantia.setEstado(nuevoEstado);

                // Si se resuelve, actualizar fecha de resolución
                if ("RESUELTO".equalsIgnoreCase(nuevoEstado)) {
                    garantia.setFechaResolucion(LocalDate.now());
                } else if ("RESUELTO".equalsIgnoreCase(estadoAnterior)) {
                    garantia.setFechaResolucion(null);
                }

                tablaGarantias.refresh();

                // Mostrar mensaje de éxito
                String mensaje = "✅ Estado actualizado exitosamente\n\n" +
                        "De: " + estadoAnterior + "\n" +
                        "A: " + nuevoEstado + "\n\n" +
                        "Factura: " + garantia.getNumeroFactura();

                if ("RESUELTO".equalsIgnoreCase(nuevoEstado)) {
                    mensaje += "\n📅 Fecha de resolución: " + LocalDate.now().format(
                            java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                }

                mostrarAlerta("Estado actualizado", mensaje);

                System.out.println("✅ Estado actualizado: " + garantia.getNumeroFactura() +
                        " (" + estadoAnterior + " → " + nuevoEstado + ")");
            }

        } catch (Exception e) {
            mostrarError("❌ Error", "No se pudo cambiar el estado: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void registrarCambioEstadoEnOdoo(GarantiaDTO garantia, String estadoAnterior, String nuevoEstado) {
        try {
            System.out.println("\n=== INTENTANDO REGISTRAR EN ODOO ===");
            System.out.println("Factura: " + garantia.getNumeroFactura());
            System.out.println("Estado anterior: " + estadoAnterior);
            System.out.println("Estado nuevo: " + nuevoEstado);

            // Crear comentario simple y seguro
            String comentario = crearComentarioSeguro(garantia, estadoAnterior, nuevoEstado);

            System.out.println("Comentario a enviar:");
            System.out.println(comentario);

            // Llamar al servicio Odoo
            odooService.agregarComentario(garantia.getNumeroFactura(), comentario);

            System.out.println("✅ Comentario registrado en Odoo exitosamente");

        } catch (Exception e) {
            System.err.println("❌ Error registrando en Odoo: " + e.getMessage());
            System.err.println("Tipo de error: " + e.getClass().getName());
            e.printStackTrace();
        }
    }

    // Este es un método PRIVADO AUXILIAR que usa el método anterior
    private String crearComentarioSeguro(GarantiaDTO garantia, String estadoAnterior, String nuevoEstado) {
        return String.format(
                "CAMBIO DE ESTADO DE GARANTIA\n" +
                        "----------------------------\n" +
                        "Producto: %s\n" +
                        "Estado anterior: %s\n" +
                        "Estado nuevo: %s\n" +
                        "Tecnico: %s\n" +
                        "Fecha: %s\n" +
                        "----------------------------\n" +
                        "Registrado desde sistema de gestion",
                garantia.getProducto(),
                estadoAnterior,
                nuevoEstado,
                garantia.getTecnicoAsignado(),
                java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
        );
    }

    private void mostrarDetallesGarantia(GarantiaDTO garantia) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("📋 Detalles de Garantía");
        alert.setHeaderText("Información completa de la garantía");
        alert.setContentText(
                "N° Factura: " + garantia.getNumeroFactura() + "\n" +
                        "Cliente: " + garantia.getCliente() + "\n" +
                        "Producto: " + garantia.getProducto() + "\n" +
                        "Descripción del problema: " + garantia.getDescripcionProblema() + "\n" +
                        "Estado: " + garantia.getEstado() + "\n" +
                        "Técnico asignado: " + garantia.getTecnicoAsignado()
        );

        alert.showAndWait();
    }

    private void cargarGarantias() {
        try {
            if (mongoService == null) {
                tablaGarantias.setPlaceholder(new Label("MongoDB no disponible"));
                return;
            }

            List<GarantiaDTO> garantias = mongoService.obtenerTodasGarantias();
            ObservableList<GarantiaDTO> datos = FXCollections.observableArrayList(garantias);
            tablaGarantias.setItems(datos);

            System.out.println("Garantías cargadas: " + garantias.size());

        } catch (Exception e) {
            System.err.println("Error cargando garantías: " + e.getMessage());
            tablaGarantias.setPlaceholder(new Label("Error: " + e.getMessage()));
        }
    }

    @FXML
    private void actualizarLista() {
        System.out.println("Actualizando lista de garantías...");
        cargarGarantias();
        mostrarAlerta("Lista actualizada", "La lista de garantías ha sido actualizada.");
    }

    public void setMongoService(MongoService service) {
        this.mongoService = service;
        cargarGarantias();
    }

    public void setOdooService(OdooService service) {
        this.odooService = service;
    }

    @FXML
    private void cerrarVentana() {
        ((Stage) tablaGarantias.getScene().getWindow()).close();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
