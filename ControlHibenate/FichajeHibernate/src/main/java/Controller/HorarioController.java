package Controller;

import Model.TrabajadorModel;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.dam.cris.Fichaje;
import com.dam.cris.Trabajador;
import Service.FichajeService;
import com.dam.cris.MainApp;

import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class HorarioController {

    @FXML private ComboBox<Trabajador> cbTrabajadores;
    @FXML private DatePicker dpFecha;
    @FXML private TableView<String[]> table;
    @FXML private TableColumn<String[], String> colFecha;
    @FXML private TableColumn<String[], String> colEntradas;
    @FXML private TableColumn<String[], String> colTotal;
    @FXML private Label lblTotalMes;
    @FXML private Label lblWeather;

    private TrabajadorModel trabajadorModel = new TrabajadorModel();
    private FichajeService service = MainApp.fichajeService;

    @FXML
    public void initialize() {
        cbTrabajadores.setItems(FXCollections.observableArrayList(trabajadorModel.findAll()));
        if (!cbTrabajadores.getItems().isEmpty()) cbTrabajadores.getSelectionModel().selectFirst();
        dpFecha.setValue(LocalDate.now());

        // configurar columnas de la tabla (usamos TableView<String[]> por simplicidad)
        colFecha.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue()[0]));
        colEntradas.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue()[1]));
        colTotal.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue()[2]));
    }

    @FXML
    public void onVerDia() {
        Trabajador t = cbTrabajadores.getValue();
        LocalDate dia = dpFecha.getValue();
        if (t == null || dia == null) return;
        List<Fichaje> fichajes = service.fichajeModel.getFichajes(t, dia, dia);
        DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");
        String entradas = fichajes.stream()
                .map(f -> f.getTimestamp().toLocalTime().withSecond(0).withNano(0).format(tf) + " (" + f.getNota() + ")")
                .collect(Collectors.joining("  |  "));
        Duration total = service.calculaHorasDia(t, dia);
        String totalStr = String.format("%02d:%02d", total.toHoursPart(), total.toMinutesPart());
        table.setItems(FXCollections.observableArrayList(new String[][]{
                {dia.toString(), entradas, totalStr}
        }));
        // Weather
        String weather = MainApp.weatherService.getWeather(LocalDate.now());
        lblWeather.setText(weather);
        // total mes
        YearMonth ym = YearMonth.from(dia);
        Duration mes = service.calculaHorasMes(t, ym);
        lblTotalMes.setText("Total mes (" + ym + "): " + String.format("%02d:%02d", mes.toHoursPart(), mes.toMinutesPart()));
    }

    @FXML
    public void onVerMes() {
        Trabajador t = cbTrabajadores.getValue();
        LocalDate fecha = dpFecha.getValue();
        if (t == null || fecha == null) return;
        YearMonth ym = YearMonth.from(fecha);
        List<String[]> rows = ym.atDay(1).datesUntil(ym.atEndOfMonth().plusDays(1))
                .map(d -> {
                    List<Fichaje> fich = service.fichajeModel.getFichajes(t, d, d);
                    String entradas = fich.stream()
                            .map(f -> f.getTimestamp().toLocalTime().withSecond(0).withNano(0).toString() + " (" + f.getNota() + ")")
                            .collect(Collectors.joining("  |  "));
                    Duration total = service.calculaHorasDia(t, d);
                    String totalStr = String.format("%02d:%02d", total.toHoursPart(), total.toMinutesPart());
                    return new String[]{d.toString(), entradas, totalStr};
                }).collect(Collectors.toList());
        table.setItems(FXCollections.observableArrayList(rows));
        Duration mesTotal = service.calculaHorasMes(t, ym);
        lblTotalMes.setText("Total mes (" + ym + "): " + String.format("%02d:%02d", mesTotal.toHoursPart(), mesTotal.toMinutesPart()));
        // Weather (muestra el actual)
        lblWeather.setText(MainApp.weatherService.getWeather(LocalDate.now()));
    }
}
