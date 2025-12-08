package Controller;


import Model.FichajeModel;
import Model.TrabajadorModel;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import com.dam.cris.Fichaje;
import com.dam.cris.Trabajador;
import Service.FichajeService;

import com.dam.cris.MainApp;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GraficosController {

    @FXML private BarChart<String, Number> barChart;
    @FXML private DatePicker dpMes;
    @FXML private Label lblAvg;

    private final TrabajadorModel trabajadorModel = new TrabajadorModel();
    public final FichajeModel fichajeModel = new FichajeModel();
    private final FichajeService service = MainApp.fichajeService;

    @FXML
    public void initialize() {
        dpMes.setValue(LocalDate.now());
    }

    @FXML
    public void onGenerar() {
        YearMonth ym = YearMonth.from(dpMes.getValue());
        List<Trabajador> trabajadores = trabajadorModel.findAll();

        int antes8 = 0;
        int despues8 = 0;
        double totalHorasMes = 0.0;
        int contDiasConHoras = 0;

        for (Trabajador t : trabajadores) {
            // recorrer días y ver primera entrada de cada día para contar estadística
            for (LocalDate d = ym.atDay(1); !d.isAfter(ym.atEndOfMonth()); d = d.plusDays(1)) {
                List<Fichaje> fichajes = fichajeModel.getFichajes(t, d, d);
                if (fichajes.isEmpty()) continue;
                // buscar primera entrada del día (nota == Entrada)
                LocalTime first = null;
                for (Fichaje f : fichajes) {
                    if ("Entrada".equalsIgnoreCase(f.getNota())) {
                        first = f.getTimestamp().toLocalTime();
                        break;
                    }
                }
                if (first != null) {
                    if (first.isBefore(LocalTime.of(8,0))) antes8++;
                    else despues8++;
                }
                // Añadir horas del día para media
                java.time.Duration dur = service.calculaHorasDia(t, d);
                if (!dur.isZero()) {
                    totalHorasMes += dur.toHours() + dur.toMinutesPart()/60.0;
                    contDiasConHoras++;
                }
            }
        }

        barChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Empleados días");
        series.getData().add(new XYChart.Data<>("Antes 08:00", antes8));
        series.getData().add(new XYChart.Data<>("Después 08:00", despues8));
        barChart.getData().add(series);

        double media = contDiasConHoras == 0 ? 0.0 : totalHorasMes / contDiasConHoras;
        lblAvg.setText(String.format("Media de horas por día entre todos: %.2f h", media));
    }
}
