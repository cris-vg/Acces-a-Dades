package app;


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.net.URL;

public class MainApp extends Application {

    private OdooService odooService;
    private MongoService mongoService;

    @Override
    public void start(Stage primaryStage) {
        try {
            System.out.println("=== INICIANDO APLICACIÓN ===");
            System.out.println("Java Version: " + System.getProperty("java.version"));

            // Inicializar servicios
            try {
                System.out.println("Inicializando OdooService...");
                odooService = new OdooService();
                System.out.println("✓ Conexión a Odoo exitosa");
            } catch (Exception e) {
                mostrarError("Error de Conexión a Odoo",
                        "No se pudo conectar a Odoo:\n" + e.getMessage() +
                                "\n\nVerifica que:\n" +
                                "1. Odoo esté corriendo en http://localhost:8069\n" +
                                "2. Las credenciales sean correctas\n" +
                                "3. La base de datos 'odoo' exista");
                return;
            }

            try {
                System.out.println("Inicializando MongoService...");
                mongoService = new MongoService();
                System.out.println("✓ Conexión a MongoDB exitosa");
            } catch (Exception e) {
                System.err.println("⚠ Advertencia: No se pudo conectar a MongoDB: " + e.getMessage());
                System.out.println("La aplicación funcionará, pero no se podrán guardar garantías en MongoDB");
                // Continuamos aunque MongoDB falle
            }

            // Cargar el FXML
            System.out.println("Cargando interfaz...");
            URL fxmlUrl = getClass().getResource("/app/principal.fxml");

            if (fxmlUrl == null) {
                mostrarError("Error", "No se encontró el archivo principal.fxml");
                System.out.println("Buscando en: " + getClass().getResource(""));
                return;
            }

            System.out.println("FXML encontrado en: " + fxmlUrl);

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Scene scene = new Scene(loader.load(), 1200, 700);

            // Pasar los servicios al controlador
            PrincipalController controller = loader.getController();
            if (controller != null) {
                controller.setOdooService(odooService);
                controller.setMongoService(mongoService);
                System.out.println("✓ Controlador inicializado y servicios asignados");
            } else {
                System.err.println("✗ Error: Controlador es null");
                mostrarError("Error", "No se pudo inicializar el controlador");
                return;
            }

            // Configurar la ventana
            primaryStage.setTitle("Sistema de Gestión de Garantías - Tienda de Electrodomésticos");
            primaryStage.setScene(scene);
            primaryStage.show();

            System.out.println("✓ Aplicación iniciada correctamente");

        } catch (Exception e) {
            mostrarError("Error Crítico",
                    "Error al iniciar la aplicación:\n" + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void stop() {
        System.out.println("Cerrando aplicación...");

        // Cerrar conexiones
        if (mongoService != null) {
            try {
                mongoService.close();
                System.out.println("✓ Conexión MongoDB cerrada");
            } catch (Exception e) {
                System.err.println("Error cerrando MongoDB: " + e.getMessage());
            }
        }

        System.out.println("Aplicación finalizada");
    }

    private void mostrarError(String titulo, String mensaje) {
        try {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(titulo);
            alert.setHeaderText(null);
            alert.setContentText(mensaje);
            alert.showAndWait();
        } catch (Exception e) {
            System.err.println("No se pudo mostrar alerta: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        System.out.println("=== LANZANDO APLICACIÓN JAVAFX ===");

        // Configuración para JavaFX si es necesario
        System.setProperty("prism.allowhidpi", "false");

        try {
            launch(args);
        } catch (Exception e) {
            System.err.println("Error fatal: " + e.getMessage());
            e.printStackTrace();
        }
    }
}