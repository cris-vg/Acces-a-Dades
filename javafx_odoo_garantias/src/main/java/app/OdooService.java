package app;

import org.apache.xmlrpc.client.XmlRpcClient;
import org.apache.xmlrpc.client.XmlRpcClientConfigImpl;
import org.apache.xmlrpc.client.XmlRpcCommonsTransportFactory;

import java.net.URL;
import java.util.*;

public class OdooService {

    private final String urlOdoo = "http://localhost:8069";
    private final String baseDatos = "odoo";
    private final String usuario = "admin";
    private final String password = "admin";

    private Integer uid;
    private XmlRpcClient client;

    public OdooService() throws Exception {
        conectar();
    }

    private void conectar() throws Exception {
        System.out.println("Conectando a Odoo...");

        try {
            // Configurar cliente para common endpoint
            XmlRpcClientConfigImpl configCommon = new XmlRpcClientConfigImpl();
            configCommon.setServerURL(new URL(urlOdoo + "/xmlrpc/2/common"));
            configCommon.setEnabledForExtensions(true);
            configCommon.setConnectionTimeout(10000);
            configCommon.setReplyTimeout(15000);

            XmlRpcClient clientCommon = new XmlRpcClient();
            clientCommon.setTransportFactory(new XmlRpcCommonsTransportFactory(clientCommon));
            clientCommon.setConfig(configCommon);

            // Autenticar
            Object result = clientCommon.execute("authenticate",
                    Arrays.asList(baseDatos, usuario, password, Collections.emptyMap()));

            if (result instanceof Integer) {
                uid = (Integer) result;
                System.out.println("✓ Autenticación exitosa. UID: " + uid);
            } else {
                throw new RuntimeException("Error de autenticación");
            }

            // Configurar cliente para object endpoint
            XmlRpcClientConfigImpl configObject = new XmlRpcClientConfigImpl();
            configObject.setServerURL(new URL(urlOdoo + "/xmlrpc/2/object"));
            configObject.setEnabledForExtensions(true);
            configObject.setConnectionTimeout(10000);
            configObject.setReplyTimeout(15000);

            client = new XmlRpcClient();
            client.setTransportFactory(new XmlRpcCommonsTransportFactory(client));
            client.setConfig(configObject);

            System.out.println("✓ Conexión establecida");

        } catch (Exception e) {
            System.err.println("✗ Error conectando: " + e.getMessage());
            throw e;
        }
    }

    public List<FacturaDTO> obtenerFacturas() {
        List<FacturaDTO> facturas = new ArrayList<>();

        try {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("OBTENIENDO FACTURAS DE ODOO");
            System.out.println("=".repeat(50));

            // 1. BUSCAR IDs DE FACTURAS
            System.out.println("1. Buscando facturas de venta...");
            Object[] ids = (Object[]) client.execute("execute_kw", Arrays.asList(
                    baseDatos, uid, password,
                    "account.move", "search",
                    Arrays.asList(
                            Arrays.asList(
                                    Arrays.asList("move_type", "=", "out_invoice")
                            )
                    )
            ));

            System.out.println("   ✓ Encontradas " + ids.length + " facturas");

            if (ids.length == 0) {
                return facturas;
            }

            // 2. LEER DETALLES
            System.out.println("2. Obteniendo detalles...");
            Object[] records = (Object[]) client.execute("execute_kw", Arrays.asList(
                    baseDatos, uid, password,
                    "account.move", "read",
                    Arrays.asList(
                            ids,
                            Arrays.asList("name", "invoice_date", "partner_id")
                    )
            ));

            System.out.println("   ✓ Detalles obtenidos de " + records.length + " facturas");

            // 3. PROCESAR RESULTADOS
            System.out.println("3. Procesando resultados:");

            for (int i = 0; i < records.length; i++) {
                try {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> factura = (Map<String, Object>) records[i];

                    String numero = factura.get("name") != null ?
                            factura.get("name").toString() : "Sin número";

                    String fecha = "";
                    if (factura.get("invoice_date") != null) {
                        fecha = factura.get("invoice_date").toString();
                    }

                    String cliente = "Desconocido";
                    Object partnerObj = factura.get("partner_id");
                    if (partnerObj instanceof Object[]) {
                        Object[] partnerArr = (Object[]) partnerObj;
                        if (partnerArr.length >= 2) {
                            cliente = partnerArr[1].toString();
                        }
                    }

                    System.out.println("   [" + (i+1) + "] " + numero + " - " + cliente);
                    facturas.add(new FacturaDTO(numero, cliente, fecha));

                } catch (Exception e) {
                    System.err.println("   Error en factura " + (i+1) + ": " + e.getMessage());
                }
            }

            System.out.println("   ✅ Total: " + facturas.size() + " facturas procesadas");

        } catch (Exception e) {
            System.err.println("\n❌ ERROR al obtener facturas: " + e.getMessage());

            // Datos de ejemplo
            System.out.println("⚠ Usando datos de ejemplo...");
            facturas.add(new FacturaDTO("INV/2025/00004", "María López", "2025-12-30"));
            facturas.add(new FacturaDTO("INV/2025/00003", "José García", "2025-12-23"));
            facturas.add(new FacturaDTO("INV/2025/00002", "María López", "2025-12-23"));
            facturas.add(new FacturaDTO("INV/2025/00001", "Juan Pérez", "2025-12-23"));
        }

        return facturas;
    }

    // NUEVO MÉTODO CORREGIDO PARA COMENTARIOS
    public void agregarComentario(String numeroFactura, String comentario) {
        try {
            System.out.println("\n[ODOO] Intentando agregar comentario...");
            System.out.println("[ODOO] Factura: " + numeroFactura);

            // 1. Buscar la factura por nombre
            Object[] ids = (Object[]) client.execute("execute_kw", Arrays.asList(
                    baseDatos, uid, password,
                    "account.move", "search",
                    Arrays.asList(
                            Arrays.asList(
                                    Arrays.asList("name", "=", numeroFactura)
                            )
                    )
            ));

            if (ids == null || ids.length == 0) {
                System.err.println("[ODOO] ❌ Factura no encontrada: " + numeroFactura);
                return;
            }

            Integer facturaId = (Integer) ids[0];
            System.out.println("[ODOO] ✓ Factura encontrada. ID: " + facturaId);

            // 2. Crear mensaje de comentario (formato SIMPLE)
            Map<String, Object> message = new HashMap<>();
            message.put("body", comentario);
            message.put("model", "account.move");
            message.put("res_id", facturaId);
            message.put("message_type", "comment");

            // 3. Enviar a Odoo
            Object resultado = client.execute("execute_kw", Arrays.asList(
                    baseDatos, uid, password,
                    "mail.message", "create",
                    Arrays.asList(message)
            ));

            System.out.println("[ODOO] ✅ Comentario creado. ID mensaje: " + resultado);

        } catch (Exception e) {
            System.err.println("[ODOO] ❌ Error agregando comentario: " + e.getMessage());
            System.err.println("[ODOO] Tipo de error: " + e.getClass().getName());

            // Intentar método alternativo
            try {
                agregarComentarioAlternativo(numeroFactura, comentario);
            } catch (Exception e2) {
                System.err.println("[ODOO] ❌ Método alternativo también falló: " + e2.getMessage());
            }
        }
    }

    // Método alternativo más simple
    private void agregarComentarioAlternativo(String numeroFactura, String comentario) throws Exception {
        System.out.println("[ODOO] Intentando método alternativo...");

        // Buscar factura de forma más permisiva
        Object[] ids = (Object[]) client.execute("execute_kw", Arrays.asList(
                baseDatos, uid, password,
                "account.move", "search",
                Arrays.asList(
                        Arrays.asList(
                                Arrays.asList("name", "ilike", "%" + numeroFactura + "%")
                        )
                ),
                new HashMap<String, Object>() {{
                    put("limit", 1);
                }}
        ));

        if (ids == null || ids.length == 0) {
            throw new RuntimeException("No se encontró la factura con método alternativo");
        }

        Integer facturaId = (Integer) ids[0];

        // Comentario ultra simple
        String comentarioSimple = "Estado garantía actualizado: " +
                comentario.substring(0, Math.min(comentario.length(), 100));

        Map<String, Object> message = new HashMap<>();
        message.put("body", comentarioSimple);
        message.put("model", "account.move");
        message.put("res_id", facturaId);
        message.put("message_type", "comment");
        message.put("subtype_id", 1); // ID para comentarios normales

        client.execute("execute_kw", Arrays.asList(
                baseDatos, uid, password,
                "mail.message", "create",
                Arrays.asList(message)
        ));

        System.out.println("[ODOO] ✅ Comentario alternativo creado");
    }

    // Método para limpiar XML
    private String limpiarParaXML(String texto) {
        if (texto == null) return "";
        return texto
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;")
                .replace("\n", " | ");
    }

    public boolean testConexion() {
        try {
            client.execute("execute_kw", Arrays.asList(
                    baseDatos, uid, password,
                    "res.users", "search_count",
                    Arrays.asList(Arrays.asList())
            ));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}