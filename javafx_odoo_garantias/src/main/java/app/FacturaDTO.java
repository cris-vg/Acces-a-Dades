package app;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class FacturaDTO {
    private String numeroFactura;
    private String cliente;
    private String fecha;  // Mantener como String para simplicidad

    public FacturaDTO(String numeroFactura, String cliente, String fecha) {
        this.numeroFactura = numeroFactura;
        this.cliente = cliente;
        this.fecha = fecha;
    }

    // Getters básicos
    public String getNumeroFactura() { return numeroFactura; }
    public String getCliente() { return cliente; }
    public String getFecha() { return fecha; }

    // Para PropertyValueFactory en la tabla
    public String getFechaFormateada() {
        if (fecha == null || fecha.isEmpty()) {
            return "";
        }

        try {
            // Intentar parsear la fecha de Odoo (normalmente viene como "2024-01-15")
            LocalDate fechaLocal = LocalDate.parse(fecha);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return fechaLocal.format(formatter);
        } catch (DateTimeParseException e) {
            // Si no se puede parsear, devolver la fecha original
            return fecha;
        }
    }

    @Override
    public String toString() {
        return numeroFactura + " - " + cliente + " - " + getFechaFormateada();
    }
}
