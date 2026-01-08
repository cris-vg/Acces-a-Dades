package app;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import javafx.application.Platform;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class PrincipalController {

    @FXML private TableView<FacturaDTO> tablaFacturas;
    @FXML private TableColumn<FacturaDTO, String> colNumero;
    @FXML private TableColumn<FacturaDTO, String> colCliente;
    @FXML private TableColumn<FacturaDTO, String> colFecha;

    @FXML private TextField txtBuscarCliente;
    @FXML private DatePicker datePickerDesde;
    @FXML private DatePicker datePickerHasta;

    @FXML private PieChart pieChartEstados;

    private OdooService odooService;
    private MongoService mongoService;
    private ObservableList<FacturaDTO> facturasObservable;

    @FXML
    public void initialize() {
        System.out.println("=== INICIALIZANDO CONTROLADOR PRINCIPAL ===");

        try {
            // Configurar tabla
            configurarTabla();

            // Inicializar la lista observable vacía
            facturasObservable = FXCollections.observableArrayList();
            tablaFacturas.setItems(facturasObservable);

            // Configurar placeholder
            tablaFacturas.setPlaceholder(new Label("Cargando facturas desde Odoo..."));

            // Configurar filtros
            configurarFiltros();

            System.out.println("✓ Controlador inicializado correctamente");

        } catch (Exception e) {
            mostrarError("Error de inicialización",
                    "Error al inicializar el controlador:\n\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void configurarTabla() {
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numeroFactura"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaFormateada"));

        tablaFacturas.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        tablaFacturas.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                crearGarantia();
            }
        });
    }

    private void configurarFiltros() {
        txtBuscarCliente.textProperty().addListener((observable, oldValue, newValue) -> {
            filtrarFacturas();
        });

        datePickerDesde.valueProperty().addListener((observable, oldValue, newValue) -> {
            filtrarFacturas();
        });

        datePickerHasta.valueProperty().addListener((observable, oldValue, newValue) -> {
            filtrarFacturas();
        });
    }

    // MÉTODO CORREGIDO: Simple y funcional
    private void cargarFacturas() {
        System.out.println("Cargando facturas desde Odoo...");

        // Ejecutar en background
        new Thread(() -> {
            try {
                List<FacturaDTO> facturas = odooService.obtenerFacturas();

                Platform.runLater(() -> {
                    if (facturas != null && !facturas.isEmpty()) {
                        facturasObservable = FXCollections.observableArrayList(facturas);
                        tablaFacturas.setItems(facturasObservable);
                        System.out.println("✅ Datos cargados: " + facturas.size() + " facturas");

                        // Actualizar dashboard
                        actualizarDashboard();
                    } else {
                        tablaFacturas.setPlaceholder(new Label("No se encontraron facturas"));
                    }
                });

            } catch (Exception e) {
                Platform.runLater(() -> {
                    mostrarError("Error al cargar facturas",
                            "No se pudieron cargar las facturas:\n\n" + e.getMessage());
                });
                e.printStackTrace();
            }
        }).start();
    }

    private void filtrarFacturas() {
        if (facturasObservable == null) return;

        String filtroCliente = txtBuscarCliente.getText().toLowerCase();
        LocalDate desde = datePickerDesde.getValue();
        LocalDate hasta = datePickerHasta.getValue();

        ObservableList<FacturaDTO> filtradas = FXCollections.observableArrayList();

        for (FacturaDTO factura : facturasObservable) {
            boolean coincide = true;

            if (!filtroCliente.isEmpty()) {
                String cliente = factura.getCliente().toLowerCase();
                if (cliente == null || !cliente.contains(filtroCliente)) {
                    coincide = false;
                }
            }

            if (coincide && desde != null) {
                try {
                    LocalDate fechaFactura = LocalDate.parse(factura.getFecha());
                    if (fechaFactura.isBefore(desde)) {
                        coincide = false;
                    }
                } catch (Exception e) {
                    // Ignorar si no se puede parsear
                }
            }

            if (coincide && hasta != null) {
                try {
                    LocalDate fechaFactura = LocalDate.parse(factura.getFecha());
                    if (fechaFactura.isAfter(hasta)) {
                        coincide = false;
                    }
                } catch (Exception e) {
                    // Ignorar si no se puede parsear
                }
            }

            if (coincide) {
                filtradas.add(factura);
            }
        }

        tablaFacturas.setItems(filtradas);
    }

    // MÉTODO CORREGIDO: Sin problemas de hilos
    private void actualizarDashboard() {
        if (mongoService == null) {
            System.out.println("MongoDB no disponible para dashboard");
            return;
        }

        // Obtener datos en background
        new Thread(() -> {
            try {
                Map<String, Integer> estadisticas = mongoService.obtenerContadoresEstados();
                long totalGarantias = mongoService.contarTotalGarantias();

                // Actualizar UI en hilo principal
                Platform.runLater(() -> {
                    actualizarGraficoEstados(estadisticas);

                    // Mostrar en consola
                    System.out.println("\n=== DASHBOARD DE GARANTÍAS ===");
                    System.out.println("Total garantías: " + totalGarantias);
                    for (Map.Entry<String, Integer> entry : estadisticas.entrySet()) {
                        System.out.println("  " + entry.getKey() + ": " + entry.getValue());
                    }
                });

            } catch (Exception e) {
                System.err.println("Error actualizando dashboard: " + e.getMessage());
            }
        }).start();
    }

    // MÉTODO CORREGIDO: Simple y seguro
    private void actualizarGraficoEstados(Map<String, Integer> estadisticas) {
        if (pieChartEstados == null) return;

        try {
            // Limpiar datos existentes
            pieChartEstados.getData().clear();

            // Crear nuevos datos
            ObservableList<PieChart.Data> nuevosDatos = FXCollections.observableArrayList();

            for (Map.Entry<String, Integer> entry : estadisticas.entrySet()) {
                if (entry.getKey() != null && entry.getValue() > 0) {
                    PieChart.Data data = new PieChart.Data(
                            entry.getKey() + " (" + entry.getValue() + ")",
                            entry.getValue()
                    );
                    nuevosDatos.add(data);
                }
            }

            // Actualizar gráfico
            pieChartEstados.setData(nuevosDatos);

            if (nuevosDatos.isEmpty()) {
                pieChartEstados.setTitle("Sin garantías registradas");
            } else {
                pieChartEstados.setTitle("Garantías por Estado (Haz clic en un segmento)");

                // Hacer el gráfico interactivo
                for (PieChart.Data data : pieChartEstados.getData()) {
                    // Aplicar colores
                    String nombre = data.getName();
                    if (nombre.contains("PENDIENTE")) {
                        data.getNode().setStyle("-fx-pie-color: #f39c12;");
                    } else if (nombre.contains("EN PROCESO")) {
                        data.getNode().setStyle("-fx-pie-color: #3498db;");
                    } else if (nombre.contains("RESUELTO")) {
                        data.getNode().setStyle("-fx-pie-color: #27ae60;");
                    } else if (nombre.contains("RECHAZADO")) {
                        data.getNode().setStyle("-fx-pie-color: #e74c3c;");
                    }

                    // Hacer clickeable
                    data.getNode().setOnMouseClicked(event -> {
                        //String estado = data.getName().split(" ")[0]; // Extraer nombre del estado
                        String estadoCompleto = obtenerEstadoCompletoDesdeData(data);
                        mostrarGarantiasPorEstado(estadoCompleto);
                    });
                    data.getNode().setCursor(javafx.scene.Cursor.HAND);
                }
            }

        } catch (Exception e) {
            System.err.println("Error actualizando gráfico: " + e.getMessage());
        }
    }

    // añado esto para comprobar el clicable en el gráfico
    private String obtenerEstadoCompletoDesdeData(PieChart.Data data) {
        String nombre = data.getName();

        // Extraer todo hasta el paréntesis
        int parentesisIndex = nombre.indexOf("(");
        if (parentesisIndex > 0) {
            return nombre.substring(0, parentesisIndex).trim();
        }

        return nombre;
    }
    // Añade este método nuevo:
    private void mostrarGarantiasPorEstado(String estadoCompleto) {
        if (mongoService == null) {
            mostrarError("Error", "MongoDB no disponible");
            return;
        }

        try {
            List<GarantiaDTO> todasGarantias = mongoService.obtenerTodasGarantias();
            List<GarantiaDTO> filtradas = todasGarantias.stream()
                    .filter(g -> g.getEstado() != null && g.getEstado().equalsIgnoreCase(estadoCompleto))
                    .toList();

            if (filtradas.isEmpty()) {
                mostrarInformacion("Garantías " + estadoCompleto,
                        "No hay garantías con estado: " + estadoCompleto);
                return;
            }

            StringBuilder mensaje = new StringBuilder();
            mensaje.append("📋 Garantías con estado: ").append(estadoCompleto).append("\n");
            mensaje.append("Total: ").append(filtradas.size()).append(" garantía(s)\n\n");

            for (int i = 0; i < filtradas.size(); i++) {
                GarantiaDTO g = filtradas.get(i);
                mensaje.append(i+1).append(". ")
                        .append(g.getNumeroFactura()).append(" - ")
                        .append(g.getProducto()).append("\n")
                        .append("   Cliente: ").append(g.getCliente()).append("\n")
                        .append("   Técnico: ").append(g.getTecnicoAsignado()).append("\n");

                if (i < filtradas.size() - 1) {
                    mensaje.append("\n");
                }
            }

            // Mostrar en ventana más grande
            TextArea textArea = new TextArea(mensaje.toString());
            textArea.setEditable(false);
            textArea.setWrapText(true);
            textArea.setPrefSize(500, 300);

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Garantías " + estadoCompleto);
            alert.setHeaderText("Lista de garantías con estado: " + estadoCompleto);
            alert.getDialogPane().setContent(textArea);
            alert.showAndWait();

        } catch (Exception e) {
            mostrarError("Error", "No se pudieron obtener las garantías: " + e.getMessage());
        }
    }

    // ========== MÉTODOS PARA LOS BOTONES DEL FXML ==========

    @FXML
    private void refrescar() {
        System.out.println("Refrescando datos...");

        txtBuscarCliente.clear();
        datePickerDesde.setValue(null);
        datePickerHasta.setValue(null);

        cargarFacturas();
        mostrarInformacion("Datos actualizados", "Los datos se han refrescado correctamente.");
    }

    @FXML
    private void verTodasGarantias() {
        System.out.println("\n=== DEBUG: INICIANDO verTodasGarantias() ===");

        try {
            // PRUEBA 1: Verificar que el archivo existe
            System.out.println("1. Buscando listaGarantias.fxml...");
            URL fxmlUrl = getClass().getResource("/app/listaGarantias.fxml");
            if (fxmlUrl == null) {
                System.err.println("❌ ERROR: No se encuentra listaGarantias.fxml");
                mostrarError("Error", "No se encuentra el archivo listaGarantias.fxml");
                return;
            }
            System.out.println("✓ Archivo encontrado en: " + fxmlUrl);

            // PRUEBA 2: Verificar servicios
            System.out.println("2. Verificando servicios...");
            if (mongoService == null) {
                System.err.println("❌ ERROR: mongoService es null");
                mostrarError("MongoDB no disponible", "MongoDB no está disponible.");
                return;
            }
            System.out.println("✓ mongoService disponible");
            System.out.println("✓ odooService disponible: " + (odooService != null));

            // PRUEBA 3: Intentar cargar el FXML
            System.out.println("3. Intentando cargar FXML...");
            FXMLLoader loader = new FXMLLoader(fxmlUrl);

            try {
                Parent root = loader.load();
                System.out.println("✓ FXML cargado exitosamente");

                // Obtener controlador
                ListaGarantiasController controller = loader.getController();
                if (controller == null) {
                    System.err.println("❌ ERROR: Controlador es null");
                    mostrarError("Error", "No se pudo inicializar el controlador");
                    return;
                }
                System.out.println("✓ Controlador obtenido");

                // Pasar servicios
                controller.setMongoService(mongoService);
                controller.setOdooService(odooService);
                System.out.println("✓ Servicios asignados al controlador");

                // Mostrar ventana
                Stage stage = new Stage();
                stage.setTitle("Gestión de Garantías");
                stage.setScene(new Scene(root, 900, 600));
                stage.show();

                System.out.println("✓ Ventana mostrada correctamente");

            } catch (Exception e) {
                System.err.println("❌ ERROR al cargar FXML: " + e.getClass().getName());
                System.err.println("Mensaje: " + e.getMessage());
                e.printStackTrace();

                // Mostrar error específico
                mostrarError("Error de carga FXML",
                        "Error al cargar la interfaz:\n\n" +
                                "Tipo: " + e.getClass().getSimpleName() + "\n" +
                                "Mensaje: " + e.getMessage());
            }

        } catch (Exception e) {
            System.err.println("❌ ERROR GENERAL en verTodasGarantias: " + e.getMessage());
            e.printStackTrace();
            mostrarError("Error crítico", "Error inesperado: " + e.getMessage());
        }

        System.out.println("=== FIN DEBUG ===\n");
    }

    @FXML
    private void probarConexion() {
        System.out.println("Probando conexiones...");

        StringBuilder resultado = new StringBuilder();

        // Probar Odoo
        try {
            if (odooService != null && odooService.testConexion()) {
                resultado.append("✅ Odoo: CONECTADO\n");
            } else {
                resultado.append("❌ Odoo: NO CONECTADO\n");
            }
        } catch (Exception e) {
            resultado.append("❌ Odoo: ERROR - ").append(e.getMessage()).append("\n");
        }

        // Probar MongoDB
        try {
            if (mongoService != null) {
                long count = mongoService.contarTotalGarantias();
                resultado.append("✅ MongoDB: CONECTADO (").append(count).append(" garantías)\n");
            } else {
                resultado.append("⚠ MongoDB: NO DISPONIBLE\n");
            }
        } catch (Exception e) {
            resultado.append("❌ MongoDB: ERROR - ").append(e.getMessage()).append("\n");
        }

        mostrarInformacion("Resultado de Prueba de Conexión", resultado.toString());
    }

    @FXML
    private void cerrarAplicacion() {
        System.out.println("Cerrando aplicación...");

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar salida");
        alert.setHeaderText("¿Está seguro de que desea salir?");
        alert.setContentText("Se cerrará la aplicación y todas las conexiones.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            if (mongoService != null) {
                try {
                    mongoService.close();
                } catch (Exception e) {
                    System.err.println("Error cerrando MongoDB: " + e.getMessage());
                }
            }

            Platform.exit();
            System.exit(0);
        }
    }

    @FXML
    private void crearGarantia() {
        FacturaDTO facturaSeleccionada = tablaFacturas.getSelectionModel().getSelectedItem();

        if (facturaSeleccionada == null) {
            mostrarAlerta("Selección requerida",
                    "Por favor, seleccione una factura de la tabla (haga clic en una fila).");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/app/garantiaForm.fxml"));
            Parent root = loader.load();

            GarantiaFormController controller = loader.getController();
            controller.setFactura(facturaSeleccionada);
            controller.setOdooService(odooService);
            controller.setMongoService(mongoService);

            Stage stage = new Stage();
            stage.setTitle("Crear Garantía - " + facturaSeleccionada.getNumeroFactura());
            stage.setScene(new Scene(root, 500, 400));
            stage.showAndWait();

            // Actualizar dashboard después de crear garantía
            actualizarDashboard();

        } catch (Exception e) {
            mostrarError("Error al crear garantía", e.getMessage());
            e.printStackTrace();
        }
    }

    // ========== MÉTODOS AUXILIARES ==========

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarInformacion(String titulo, String mensaje) {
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

    // ========== GETTERS Y SETTERS ==========

    public void setOdooService(OdooService servicio) {
        this.odooService = servicio;
        System.out.println("Servicio Odoo asignado al controlador principal");

        // Cargar facturas después de asignar el servicio
        cargarFacturas();
    }

    public void setMongoService(MongoService servicio) {
        this.mongoService = servicio;
        System.out.println("Servicio MongoDB asignado al controlador principal");
    }

    public void abrirGestionEstados() {
        verTodasGarantias();
    }
}