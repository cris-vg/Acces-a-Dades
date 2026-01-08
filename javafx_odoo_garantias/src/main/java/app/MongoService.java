package app;

import com.mongodb.client.*;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MongoService {

    private MongoClient mongoClient;
    private MongoDatabase database;
    private MongoCollection<Document> garantiasCollection;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public MongoService() {
        try {
            System.out.println("Conectando a MongoDB...");

            String connectionString = "mongodb://root:2DAM2025@localhost:27017/?authSource=admin&retryWrites=true&w=majority";
            mongoClient = MongoClients.create(connectionString);

            // Probar conexión
            mongoClient.listDatabaseNames().first();
            System.out.println("Conexión a MongoDB establecida");

            database = mongoClient.getDatabase("tienda_garantias");
            garantiasCollection = database.getCollection("garantias");

            // Crear la colección si no existe
            if (!collectionExists("garantias")) {
                database.createCollection("garantias");
                System.out.println("Colección 'garantias' creada");
            }

            // Crear índices
            crearIndices();

            System.out.println("✓ Servicio MongoDB inicializado correctamente");

        } catch (Exception e) {
            System.err.println("✗ Error inicializando MongoDB: " + e.getMessage());
            throw new RuntimeException("No se pudo conectar a MongoDB", e);
        }
    }

    private boolean collectionExists(String collectionName) {
        for (String name : database.listCollectionNames()) {
            if (name.equals(collectionName)) {
                return true;
            }
        }
        return false;
    }

    private void crearIndices() {
        try {
            Document indexNumeroFactura = new Document("numero_factura", 1);
            garantiasCollection.createIndex(indexNumeroFactura);

            Document indexCliente = new Document("cliente", 1);
            garantiasCollection.createIndex(indexCliente);

            Document indexFecha = new Document("fecha_creacion", -1);
            garantiasCollection.createIndex(indexFecha);

            System.out.println("Índices creados correctamente");

        } catch (Exception e) {
            System.err.println("Error creando índices: " + e.getMessage());
        }
    }

    // MÉTODO CORREGIDO: Siempre poner estado PENDIENTE
    public void guardarGarantia(GarantiaDTO garantia) {
        try {
            Document doc = new Document()
                    .append("numero_factura", garantia.getNumeroFactura())
                    .append("cliente", garantia.getCliente())
                    .append("producto", garantia.getProducto())
                    .append("descripcion_problema", garantia.getDescripcionProblema())
                    .append("estado", "PENDIENTE")  // SIEMPRE PENDIENTE al crear
                    .append("tecnico_asignado",
                            garantia.getTecnicoAsignado() != null &&
                                    !garantia.getTecnicoAsignado().isEmpty() ?
                                    garantia.getTecnicoAsignado() : "NO ASIGNADO")
                    .append("fecha_creacion", LocalDateTime.now().format(DATE_FORMATTER));

            garantiasCollection.insertOne(doc);
            System.out.println("✓ Garantía guardada en MongoDB");

        } catch (Exception e) {
            System.err.println("✗ Error guardando garantía: " + e.getMessage());
            throw e;
        }
    }

    // ========== MÉTODOS PARA LISTA DE GARANTÍAS ==========

    public List<GarantiaDTO> obtenerTodasGarantias() {
        List<GarantiaDTO> garantias = new ArrayList<>();

        try {
            FindIterable<Document> documentos = garantiasCollection.find()
                    .sort(new Document("fecha_creacion", -1));

            for (Document doc : documentos) {
                GarantiaDTO garantia = convertirDocumentoAGarantia(doc);
                garantias.add(garantia);
            }

            System.out.println("Garantías obtenidas: " + garantias.size());

        } catch (Exception e) {
            System.err.println("Error obteniendo garantías: " + e.getMessage());
        }

        return garantias;
    }

    public List<GarantiaDTO> obtenerGarantiasPorCliente(String cliente) {
        List<GarantiaDTO> garantias = new ArrayList<>();

        try {
            Bson filtro = Filters.regex("cliente", cliente, "i");
            FindIterable<Document> documentos = garantiasCollection.find(filtro)
                    .sort(new Document("fecha_creacion", -1));

            for (Document doc : documentos) {
                garantias.add(convertirDocumentoAGarantia(doc));
            }

        } catch (Exception e) {
            System.err.println("Error obteniendo garantías por cliente: " + e.getMessage());
        }

        return garantias;
    }

    public List<GarantiaDTO> obtenerGarantiasPorFactura(String numeroFactura) {
        List<GarantiaDTO> garantias = new ArrayList<>();

        try {
            Bson filtro = Filters.eq("numero_factura", numeroFactura);
            FindIterable<Document> documentos = garantiasCollection.find(filtro)
                    .sort(new Document("fecha_creacion", -1));

            for (Document doc : documentos) {
                garantias.add(convertirDocumentoAGarantia(doc));
            }

        } catch (Exception e) {
            System.err.println("Error obteniendo garantías por factura: " + e.getMessage());
        }

        return garantias;
    }

    // MÉTODO CORREGIDO: Manejar Boolean y null correctamente
    private GarantiaDTO convertirDocumentoAGarantia(Document doc) {
        GarantiaDTO garantia = new GarantiaDTO();

        try {
            // Campos básicos (siempre deben existir)
            garantia.setNumeroFactura(doc.getString("numero_factura"));
            garantia.setCliente(doc.getString("cliente"));
            garantia.setProducto(doc.getString("producto"));

            // Descripción (puede ser null)
            Object descObj = doc.get("descripcion_problema");
            if (descObj != null) {
                garantia.setDescripcionProblema(descObj.toString());
            }

            // Estado: si es null o Boolean, usar "PENDIENTE"
            Object estadoObj = doc.get("estado");
            if (estadoObj instanceof Boolean) {
                garantia.setEstado("PENDIENTE");
            } else if (estadoObj != null) {
                garantia.setEstado(estadoObj.toString());
            } else {
                garantia.setEstado("PENDIENTE");
            }

            // Técnico: si es Boolean, usar "NO ASIGNADO"
            Object tecnicoObj = doc.get("tecnico_asignado");
            if (tecnicoObj instanceof Boolean) {
                garantia.setTecnicoAsignado("NO ASIGNADO");
            } else if (tecnicoObj != null) {
                garantia.setTecnicoAsignado(tecnicoObj.toString());
            } else {
                garantia.setTecnicoAsignado("NO ASIGNADO");
            }

            // Fecha de resolución
            Object fechaResolucionObj = doc.get("fecha_resolucion");
            if (fechaResolucionObj != null) {
                try {
                    LocalDate fechaResolucion = LocalDate.parse(fechaResolucionObj.toString());
                    garantia.setFechaResolucion(fechaResolucion);
                } catch (Exception e) {
                    System.err.println("Error parseando fecha_resolucion: " + e.getMessage());
                }
            }

            // Fecha de creación (si existe)
            Object fechaCreacionObj = doc.get("fecha_creacion");
            if (fechaCreacionObj != null) {
                try {
                    String fechaStr = fechaCreacionObj.toString();
                    LocalDateTime fechaTime = LocalDateTime.parse(fechaStr, DATE_FORMATTER);
                    garantia.setFechaCreacion(fechaTime.toLocalDate());
                } catch (Exception e) {
                    System.err.println("Error parseando fecha_creacion: " + e.getMessage());
                }
            }

        } catch (Exception e) {
            System.err.println("Error convirtiendo documento: " + e.getMessage());
            // Asignar valores por defecto
            garantia.setEstado("PENDIENTE");
            garantia.setTecnicoAsignado("NO ASIGNADO");
        }

        return garantia;
    }

    // ========== MÉTODOS PARA ESTADÍSTICAS ==========

    public List<Document> obtenerEstadisticasGarantias() {
        List<Document> estadisticas = new ArrayList<>();

        try {
            // Agrupar por estado, usando "PENDIENTE" si es null
            Bson groupByEstado = Aggregates.group(
                    new Document("$ifNull", Arrays.asList("$estado", "PENDIENTE")),
                    Accumulators.sum("cantidad", 1)
            );

            for (Document doc : garantiasCollection.aggregate(Arrays.asList(groupByEstado))) {
                estadisticas.add(doc);
            }

        } catch (Exception e) {
            System.err.println("Error obteniendo estadísticas: " + e.getMessage());
        }

        return estadisticas;
    }

    public Map<String, Integer> obtenerContadoresEstados() {
        Map<String, Integer> contadores = new HashMap<>();

        try {
            List<Document> stats = obtenerEstadisticasGarantias();

            for (Document doc : stats) {
                if (doc.containsKey("_id") && doc.containsKey("cantidad")) {
                    String estado = doc.getString("_id");
                    Integer cantidad = doc.getInteger("cantidad");
                    if (estado != null) {
                        contadores.put(estado, cantidad);
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error obteniendo contadores: " + e.getMessage());
        }

        // Asegurar que todos los estados existan en el mapa
        String[] estados = {"PENDIENTE", "EN PROCESO", "RESUELTO", "RECHAZADO"};
        for (String estado : estados) {
            contadores.putIfAbsent(estado, 0);
        }

        return contadores;
    }

    public long contarTotalGarantias() {
        try {
            return garantiasCollection.countDocuments();
        } catch (Exception e) {
            System.err.println("Error contando garantías: " + e.getMessage());
            return 0;
        }
    }

    // ========== MÉTODOS PARA ACTUALIZAR/ELIMINAR ==========

    public void actualizarEstadoGarantia(String numeroFactura, String nuevoEstado) {
        try {
            System.out.println("\n=== ACTUALIZANDO ESTADO DE GARANTÍA ===");
            System.out.println("Factura: " + numeroFactura);
            System.out.println("Nuevo estado: " + nuevoEstado);

            Bson filtro = Filters.eq("numero_factura", numeroFactura);

            // Verificar si la garantía existe
            Document garantiaExistente = garantiasCollection.find(filtro).first();
            if (garantiaExistente == null) {
                System.err.println("❌ Garantía no encontrada: " + numeroFactura);
                throw new RuntimeException("Garantía no encontrada: " + numeroFactura);
            }

            String estadoAnterior = garantiaExistente.getString("estado");
            System.out.println("Estado anterior: " + estadoAnterior);

            // Preparar campos para actualizar
            List<Bson> updates = new ArrayList<>();
            updates.add(Updates.set("estado", nuevoEstado));
            updates.add(Updates.set("fecha_actualizacion",
                    LocalDateTime.now().format(DATE_FORMATTER)));

            // Manejar fecha de resolución
            if ("RESUELTO".equalsIgnoreCase(nuevoEstado)) {
                String fechaResolucion = LocalDate.now().toString();
                updates.add(Updates.set("fecha_resolucion", fechaResolucion));
                System.out.println("✓ Fecha de resolución añadida: " + fechaResolucion);
            } else if ("RESUELTO".equalsIgnoreCase(estadoAnterior)) {
                // Si cambia de RESUELTO a otro estado, limpiar fecha_resolucion
                updates.add(Updates.set("fecha_resolucion", null));
                System.out.println("✓ Fecha de resolución eliminada (cambio de RESUELTO)");
            }

            // Combinar todas las actualizaciones
            Bson actualizacion = Updates.combine(updates);

            // Ejecutar actualización
            UpdateResult resultado = garantiasCollection.updateOne(filtro, actualizacion);

            if (resultado.getModifiedCount() > 0) {
                System.out.println("✅ Estado actualizado exitosamente");
                System.out.println("   " + estadoAnterior + " → " + nuevoEstado);
            } else {
                System.out.println("⚠ No se modificó ningún documento (¿ya tenía ese estado?)");
            }

        } catch (Exception e) {
            System.err.println("❌ Error actualizando estado: " + e.getMessage());
            throw new RuntimeException("Error al actualizar estado: " + e.getMessage(), e);
        }
    }

    public void eliminarGarantia(String numeroFactura) {
        try {
            Bson filtro = Filters.eq("numero_factura", numeroFactura);
            garantiasCollection.deleteOne(filtro);
            System.out.println("Garantía eliminada: " + numeroFactura);

        } catch (Exception e) {
            System.err.println("Error eliminando garantía: " + e.getMessage());
        }
    }

    public void close() {
        try {
            if (mongoClient != null) {
                mongoClient.close();
                System.out.println("Conexión a MongoDB cerrada");
            }
        } catch (Exception e) {
            System.err.println("Error cerrando MongoDB: " + e.getMessage());
        }
    }
}