package app;

import java.time.LocalDate;

public class GarantiaDTO {
    private String numeroFactura;
    private String cliente;
    private String producto;
    private String descripcionProblema;
    private String estado;
    private LocalDate fechaCreacion;
    private LocalDate fechaResolucion;
    private String tecnicoAsignado;

    public GarantiaDTO() {
        this.estado = "PENDIENTE";
        this.fechaCreacion = LocalDate.now();
        this.tecnicoAsignado = "NO ASIGNADO";
    }

    // Constructor con parámetros
    public GarantiaDTO(String numeroFactura, String cliente, String producto,
                       String descripcionProblema, String tecnicoAsignado) {
        this();
        this.numeroFactura = numeroFactura;
        this.cliente = cliente;
        this.producto = producto;
        this.descripcionProblema = descripcionProblema;
        if (tecnicoAsignado != null && !tecnicoAsignado.isEmpty()) {
            this.tecnicoAsignado = tecnicoAsignado;
        }
    }

    // Getters y Setters (mantén los existentes)
    public String getNumeroFactura() { return numeroFactura; }
    public void setNumeroFactura(String numeroFactura) { this.numeroFactura = numeroFactura; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public String getProducto() { return producto; }
    public void setProducto(String producto) { this.producto = producto; }

    public String getDescripcionProblema() { return descripcionProblema; }
    public void setDescripcionProblema(String descripcionProblema) { this.descripcionProblema = descripcionProblema; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDate getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDate fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDate getFechaResolucion() { return fechaResolucion; }
    public void setFechaResolucion(LocalDate fechaResolucion) { this.fechaResolucion = fechaResolucion; }

    public String getTecnicoAsignado() { return tecnicoAsignado; }
    public void setTecnicoAsignado(String tecnicoAsignado) { this.tecnicoAsignado = tecnicoAsignado; }

    // ========== NUEVOS MÉTODOS MEJORADOS ==========

    // Obtener clase CSS según estado
    public String getEstadoStyleClass() {
        if (estado == null) return "estado-pendiente";

        switch (estado.toUpperCase()) {
            case "PENDIENTE":
                return "estado-pendiente";
            case "EN PROCESO":
                return "estado-proceso";
            case "RESUELTO":
                return "estado-resuelto";
            case "RECHAZADO":
                return "estado-rechazado";
            default:
                return "estado-pendiente";
        }
    }

    // Formatear fecha de creación
    public String getFechaCreacionFormateada() {
        if (fechaCreacion == null) return "No disponible";
        return fechaCreacion.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    // Formatear fecha de resolución
    public String getFechaResolucionFormateada() {
        if (fechaResolucion == null) return "Pendiente";
        return fechaResolucion.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    // Verificar si está resuelta
    public boolean isResuelta() {
        return "RESUELTO".equalsIgnoreCase(estado);
    }

    // Verificar si está pendiente
    public boolean isPendiente() {
        return "PENDIENTE".equalsIgnoreCase(estado);
    }

    @Override
    public String toString() {
        return String.format("Garantía [Factura: %s, Cliente: %s, Producto: %s, Estado: %s]",
                numeroFactura, cliente, producto, estado);
    }
}
