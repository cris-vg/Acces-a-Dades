package Service;


import Model.FichajeModel;
import Model.HibernateUtil;
import Model.TrabajadorModel;
import com.dam.cris.Fichaje;
import com.dam.cris.Trabajador;
import org.hibernate.Session;

import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FichajeService {

    private final TrabajadorModel trabajadorModel;
    public final FichajeModel fichajeModel;

    public FichajeService(TrabajadorModel tModel, FichajeModel fModel) {
        this.trabajadorModel = tModel;
        this.fichajeModel = fModel;
    }

    public enum Tipo { ENTRADA, SALIDA }

    public static class FichajeResult {
        public final Trabajador trabajador;
        public final Fichaje fichaje;
        public final Tipo tipo;

        public FichajeResult(Trabajador trabajador, Fichaje fichaje, Tipo tipo) {
            this.trabajador = trabajador;
            this.fichaje = fichaje;
            this.tipo = tipo;
        }
    }

    /**
     * Método para fichar: encuentra el trabajador por tarjeta, valida PIN y crea un fichaje.
     */
    public FichajeResult fichar(String tarjeta, String pin) {

        String tarjetaInput = tarjeta != null ? tarjeta.trim() : "";

        // ► USAR SIEMPRE TrabajadorModel, no consultas dobles
        Trabajador t = trabajadorModel.findByTarjeta(tarjetaInput);

        if (t == null) {
            throw new IllegalArgumentException("Tarjeta no encontrada");
        }

        if (!t.getPin().equals(pin)) {
            throw new SecurityException("PIN incorrecto");
        }

        // Determinar tipo
        LocalDateTime ahora = LocalDateTime.now();
        Optional<Fichaje> ult = fichajeModel.getUltimoFichaje(t);

        Tipo tipo = Tipo.ENTRADA;
        if (ult.isPresent()) {
            Fichaje u = ult.get();
            if (u.getTimestamp().toLocalDate().equals(ahora.toLocalDate())) {
                tipo = "Entrada".equalsIgnoreCase(u.getNota()) ? Tipo.SALIDA : Tipo.ENTRADA;
            }
        }

        // Guardar fichaje
        Fichaje f = new Fichaje();
        f.setTrabajador(t);
        f.setTimestamp(ahora);
        f.setNota(tipo == Tipo.ENTRADA ? "Entrada" : "Salida");

        fichajeModel.save(f);

        return new FichajeResult(t, f, tipo);
    }
    /**
     * Calcula horas trabajadas en un día sumando pares entrada-salida.
     */
    public Duration calculaHorasDia(Trabajador t, LocalDate dia) {
        List<Fichaje> fichajes = fichajeModel.getFichajes(t, dia, dia);
        if (fichajes.isEmpty()) return Duration.ZERO;

        List<LocalDateTime> times = new ArrayList<>();
        for (Fichaje f : fichajes) times.add(f.getTimestamp());

        Duration total = Duration.ZERO;
        for (int i = 0; i + 1 < times.size(); i += 2) {
            LocalDateTime in = times.get(i);
            LocalDateTime out = times.get(i + 1);
            if (out.isAfter(in)) total = total.plus(Duration.between(in, out));
        }
        return total;
    }

    /**
     * Calcula horas trabajadas en un mes.
     */
    public Duration calculaHorasMes(Trabajador t, YearMonth mes) {
        LocalDate desde = mes.atDay(1);
        LocalDate hasta = mes.atEndOfMonth();
        Duration suma = Duration.ZERO;
        for (LocalDate d = desde; !d.isAfter(hasta); d = d.plusDays(1)) {
            suma = suma.plus(calculaHorasDia(t, d));
        }
        return suma;
    }
}