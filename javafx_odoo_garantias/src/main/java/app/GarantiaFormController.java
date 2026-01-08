package app;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class GarantiaFormController {

    @FXML private TextField txtFactura;
    @FXML private TextField txtCliente;
    @FXML private TextField txtProducto;
    @FXML private TextField txtTecnico;
    @FXML private TextArea txtProblema;

    private FacturaDTO factura;
    private OdooService odooService;
    private MongoService mongoService;

    @FXML
    public void initialize() {
        System.out.println("Inicializando formulario de garantía...");

        // Configurar validaciones
        configurarValidaciones();
    }

    private void configurarValidaciones() {
        // Marcar campos obligatorios
        txtProducto.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.trim().isEmpty()) {
                txtProducto.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2;");
            } else {
                txtProducto.setStyle("");
            }
        });

        txtProblema.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.trim().isEmpty()) {
                txtProblema.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2;");
            } else {
                txtProblema.setStyle("");
            }
        });
    }

    public void setFactura(FacturaDTO factura) {
        this.factura = factura;
        if (factura != null) {
            txtFactura.setText(factura.getNumeroFactura());
            txtCliente.setText(factura.getCliente());
            System.out.println("Factura cargada: " + factura.getNumeroFactura());
        }
    }

    public void setOdooService(OdooService service) {
        this.odooService = service;
    }

    public void setMongoService(MongoService service) {
        this.mongoService = service;
    }

    @FXML
    private void guardarGarantia() {
        System.out.println("Procesando guardado de garantía...");

        try {
            // Validar campos obligatorios
            if (txtProducto.getText() == null || txtProducto.getText().trim().isEmpty()) {
                mostrarError("❌ Campo obligatorio", "El producto es obligatorio");
                txtProducto.requestFocus();
                return;
            }

            if (txtProblema.getText() == null || txtProblema.getText().trim().isEmpty()) {
                mostrarError("❌ Campo obligatorio", "La descripción del problema es obligatoria");
                txtProblema.requestFocus();
                return;
            }

            String producto = txtProducto.getText().trim();
            String problema = txtProblema.getText().trim();
            String tecnico = txtTecnico.getText().trim();

            if (tecnico.isEmpty()) {
                tecnico = "NO ASIGNADO";
            }

            // Crear DTO de garantía
            GarantiaDTO garantia = new GarantiaDTO();
            garantia.setNumeroFactura(factura.getNumeroFactura());
            garantia.setCliente(factura.getCliente());
            garantia.setProducto(producto);
            garantia.setDescripcionProblema(problema);
            garantia.setTecnicoAsignado(tecnico);
            garantia.setEstado("PENDIENTE");

            // Guardar en MongoDB
            boolean mongoGuardado = false;
            if (mongoService != null) {
                try {
                    mongoService.guardarGarantia(garantia);
                    mongoGuardado = true;
                    System.out.println("✓ Garantía guardada en MongoDB");
                } catch (Exception e) {
                    System.err.println("✗ Error guardando en MongoDB: " + e.getMessage());
                }
            }

            // Agregar comentario en Odoo (NO bloqueante)
            if (odooService != null) {
                try {
                    String comentario = String.format(
                            "GARANTÍA CREADA\nProducto: %s\nProblema: %s\nTécnico: %s\nFecha: %s",
                            producto,
                            problema,
                            tecnico,
                            java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                    );

                    // Ejecutar en background para no bloquear la UI
                    new Thread(() -> {
                        try {
                            odooService.agregarComentario(factura.getNumeroFactura(), comentario);
                            System.out.println("✓ Comentario enviado a Odoo");
                        } catch (Exception e) {
                            System.err.println("⚠ No se pudo enviar comentario a Odoo: " + e.getMessage());
                        }
                    }).start();

                } catch (Exception e) {
                    System.err.println("✗ Error preparando comentario para Odoo: " + e.getMessage());
                }
            }

            // Mostrar resultado
            StringBuilder mensaje = new StringBuilder();
            mensaje.append("✅ Garantía procesada:\n\n");
            mensaje.append("Factura: ").append(garantia.getNumeroFactura()).append("\n");
            mensaje.append("Cliente: ").append(garantia.getCliente()).append("\n");
            mensaje.append("Producto: ").append(garantia.getProducto()).append("\n");
            mensaje.append("Estado: ").append(garantia.getEstado()).append("\n");
            mensaje.append("Técnico: ").append(garantia.getTecnicoAsignado()).append("\n\n");

            if (mongoGuardado) {
                mensaje.append("✅ Guardado en MongoDB\n");
            } else {
                mensaje.append("⚠ No se pudo guardar en MongoDB\n");
            }

            mensaje.append("📝 Comentario enviado a Odoo en segundo plano");

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Proceso completado");
            alert.setHeaderText(null);
            alert.setContentText(mensaje.toString());
            alert.showAndWait();

            // Cerrar ventana
            cerrarVentana();

        } catch (Exception e) {
            mostrarError("❌ Error crítico",
                    "Ocurrió un error inesperado al guardar la garantía:\n\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean validarCampos() {
        StringBuilder errores = new StringBuilder();

        if (txtProducto.getText() == null || txtProducto.getText().trim().isEmpty()) {
            errores.append("• El producto es obligatorio\n");
            txtProducto.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2;");
        }

        if (txtProblema.getText() == null || txtProblema.getText().trim().isEmpty()) {
            errores.append("• La descripción del problema es obligatoria\n");
            txtProblema.setStyle("-fx-border-color: #e74c3c; -fx-border-width: 2;");
        }

        if (errores.length() > 0) {
            mostrarError("❌ Campos obligatorios",
                    "Por favor, complete los siguientes campos:\n\n" + errores.toString());
            return false;
        }

        return true;
    }

    private String crearComentarioGarantia(String producto, String problema, String tecnico, boolean mongoGuardado) {
        StringBuilder comentario = new StringBuilder();
        comentario.append("🔧 GESTIÓN DE GARANTÍA\n");
        comentario.append("══════════════════════\n");
        comentario.append("📋 Producto: ").append(producto).append("\n");
        comentario.append("⚠️  Problema: ").append(problema).append("\n");
        comentario.append("👨‍🔧 Técnico: ").append(tecnico).append("\n");
        comentario.append("📅 Fecha: ").append(java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        comentario.append("📊 Estado: PENDIENTE\n");

        if (mongoGuardado) {
            comentario.append("💾 Guardado en sistema de garantías\n");
        } else {
            comentario.append("⚠️  No se pudo guardar en sistema de garantías\n");
        }

        comentario.append("══════════════════════\n");
        comentario.append("ID: GAR").append(System.currentTimeMillis()).append("\n");

        return comentario.toString();
    }

    private void mostrarResultado(boolean mongoGuardado, boolean odooGuardado, GarantiaDTO garantia) {
        StringBuilder mensaje = new StringBuilder();
        mensaje.append("✅ Garantía procesada:\n\n");
        mensaje.append("Factura: ").append(garantia.getNumeroFactura()).append("\n");
        mensaje.append("Cliente: ").append(garantia.getCliente()).append("\n");
        mensaje.append("Producto: ").append(garantia.getProducto()).append("\n");
        mensaje.append("Estado: ").append(garantia.getEstado()).append("\n");
        mensaje.append("Técnico: ").append(garantia.getTecnicoAsignado()).append("\n\n");

        if (mongoGuardado && odooGuardado) {
            mensaje.append("✅ Guardado completo en MongoDB y Odoo");
        } else if (odooGuardado) {
            mensaje.append("⚠️  Guardado solo en Odoo (MongoDB falló)");
        } else if (mongoGuardado) {
            mensaje.append("⚠️  Guardado solo en MongoDB (Odoo falló)");
        } else {
            mensaje.append("❌ No se pudo guardar en ningún sistema");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Proceso completado");
        alert.setHeaderText(null);
        alert.setContentText(mensaje.toString());
        alert.showAndWait();
    }

    @FXML
    private void cancelar() {
        System.out.println("Operación cancelada por el usuario");

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar cancelación");
        alert.setHeaderText("¿Está seguro de cancelar?");
        alert.setContentText("Los datos ingresados no se guardarán.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            cerrarVentana();
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtFactura.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}