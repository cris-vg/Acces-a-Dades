package Controller;

import Model.HibernateUtil;
import com.dam.cris.MainApp;
import com.dam.cris.Trabajador;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import Service.FichajeService;
import Service.FichajeService.FichajeResult;
import org.hibernate.Session;


import java.io.IOException;
import java.util.List;

public class LoginController {

    @FXML private TextField tfTarjeta;
    @FXML private PasswordField pfPin;
    @FXML private Label lblStatus;

   @FXML
     public void testTarjeta() {
        String tarjetaInput = tfTarjeta.getText();
        System.out.println("Input tarjeta: '" + tarjetaInput + "'");
        System.out.println("LENGTH: " + tarjetaInput.length());
        for (int i = 0; i < tarjetaInput.length(); i++) {
            System.out.println("Char " + i + ": '" + tarjetaInput.charAt(i) + "' (ASCII " + (int) tarjetaInput.charAt(i) + ")");
        }

        // Ahora probamos la búsqueda con Hibernate
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            List<Trabajador> lista = s.createQuery("from Trabajador", Trabajador.class).list();
            System.out.println("Tarjetas en la base de datos:");
            for (Trabajador tr : lista) {
                System.out.println("'" + tr.getTarjeta() + "' " + tr.getNombre());
            }

            // Buscamos la tarjeta
            Trabajador t = lista.stream()
                    .filter(tr -> tr.getTarjeta().equals(tarjetaInput))
                    .findFirst()
                    .orElse(null);

            if (t == null) {
                System.out.println("No se encontró la tarjeta en Hibernate.");
            } else {
                System.out.println("¡Tarjeta encontrada!: " + t.getNombre());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onFichar() {
        String tarjeta = tfTarjeta.getText().trim();
        // DEBUG DEFINITIVO
        System.out.println(">>> [onFichar] Tarjeta RAW = [" + tarjeta + "]");
        for (int i = 0; i < tarjeta.length(); i++) {
            System.out.println("Char " + i + " = '" + tarjeta.charAt(i) + "' ASCII=" + (int) tarjeta.charAt(i));
        }

        String pin = pfPin.getText().trim();
        if (tarjeta.isEmpty() || pin.isEmpty()) {
            lblStatus.setText("Introduce tarjeta y PIN.");
            return;
        }
        try {
            FichajeResult res = MainApp.fichajeService.fichar(tarjeta, pin);
            lblStatus.setText(String.format("%s - %s: %s", res.trabajador.getNombre(), res.tipo, res.fichaje.getTimestamp().toLocalTime().withSecond(0).withNano(0)));
            tfTarjeta.clear();
            pfPin.clear();
        } catch (IllegalArgumentException ex) {
            lblStatus.setText("Tarjeta no encontrada.");
        } catch (SecurityException ex) {
            lblStatus.setText("PIN incorrecto.");
        } catch (Exception ex) {
            lblStatus.setText("Error: " + ex.getMessage());
        }
    }

    private void openWindow(String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/dam/cris/" + fxml));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            lblStatus.setText("No se pudo abrir " + title + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void onOpenRegistro() {
        openWindow("registro.fxml", "Registro de Trabajadores");
    }

    @FXML
    public void onOpenHorario() {
        openWindow("horario.fxml", "Horario / Resumen");
    }

    @FXML
    public void onOpenGraficos() {
        openWindow("graficos.fxml", "Gráficos y estadísticas");
    }
}