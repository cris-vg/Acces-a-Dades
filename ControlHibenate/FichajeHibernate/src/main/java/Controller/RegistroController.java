package Controller;

import Model.TrabajadorModel;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.dam.cris.Trabajador;

public class RegistroController {

    @FXML private TextField tfNombre, tfTarjeta, tfPin, tfCargo;
    @FXML private TableView<Trabajador> table;
    @FXML private TableColumn<Trabajador, Long> colId;
    @FXML private TableColumn<Trabajador, String> colNombre, colTarjeta, colCargo;
    @FXML private Label lblMsg;

    private final TrabajadorModel trabajadorModel = new TrabajadorModel();
    private ObservableList<Trabajador> lista = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getId()));
        colNombre.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getNombre()));
        colTarjeta.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getTarjeta()));
        colCargo.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCargo()));

        table.setItems(lista);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                tfNombre.setText(sel.getNombre());
                tfTarjeta.setText(sel.getTarjeta());
                tfPin.setText(sel.getPin());
                tfCargo.setText(sel.getCargo());
            }
        });

        refreshList();
    }

    private void refreshList() {
        lista.setAll(trabajadorModel.findAll());
        lblMsg.setText("Registros: " + lista.size());
    }

    @FXML
    public void onGuardar() {
        String nombre = tfNombre.getText().trim();
        String tarjeta = tfTarjeta.getText().trim();
        String pin = tfPin.getText().trim();
        String cargo = tfCargo.getText().trim();
        if (nombre.isEmpty() || tarjeta.isEmpty() || pin.isEmpty()) {
            lblMsg.setText("Nombre, tarjeta y PIN obligatorios.");
            return;
        }
        // comprobar si existe tarjeta
        Trabajador ex = trabajadorModel.findByTarjeta(tarjeta);
        if (ex != null) {
            ex.setNombre(nombre);
            ex.setPin(pin);
            ex.setCargo(cargo);
            trabajadorModel.save(ex);
            lblMsg.setText("Trabajador actualizado.");
        } else {
            Trabajador t = new Trabajador(nombre, tarjeta, pin, cargo);
            trabajadorModel.save(t);
            lblMsg.setText("Trabajador creado.");
        }
        refreshList();
        clearForm();
    }

    @FXML
    public void onEliminar() {
        Trabajador sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            lblMsg.setText("Selecciona un trabajador para eliminar.");
            return;
        }
        trabajadorModel.delete(sel);
        lblMsg.setText("Eliminado.");
        refreshList();
        clearForm();
    }

    @FXML
    public void onRefrescar() {
        refreshList();
    }

    private void clearForm() {
        tfNombre.clear();
        tfTarjeta.clear();
        tfPin.clear();
        tfCargo.clear();
        table.getSelectionModel().clearSelection();
    }
}