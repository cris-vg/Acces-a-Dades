package app;

import java.net.URL;
import java.util.Arrays;
import java.util.HashMap;

public class TestOdooSuperSimple {
    public static void main(String[] args) {
        System.out.println("=== TEST SUPER SIMPLE ODOO ===");

        try {
            // Solo probar la autenticación
            System.out.println("Probando conexión a Odoo...");

            org.apache.xmlrpc.client.XmlRpcClient client = new org.apache.xmlrpc.client.XmlRpcClient();
            org.apache.xmlrpc.client.XmlRpcClientConfigImpl config = new org.apache.xmlrpc.client.XmlRpcClientConfigImpl();
            config.setServerURL(new URL("http://localhost:8069/xmlrpc/2/common"));
            client.setConfig(config);

            Object result = client.execute("authenticate",
                    Arrays.asList("odoo", "admin", "admin", new HashMap<>()));

            System.out.println("✅ CONEXIÓN EXITOSA!");
            System.out.println("UID obtenido: " + result);
            System.out.println("Tipo: " + result.getClass().getName());

        } catch (Exception e) {
            System.err.println("❌ ERROR: " + e.getMessage());

            if (e.getMessage().contains("Connection refused")) {
                System.err.println("\n⚠ Odoo no está corriendo o el puerto 8069 no está accesible.");
                System.err.println("Ejecuta estos comandos:");
                System.err.println("   docker-compose -f [tu-archivo-compose] ps");
                System.err.println("   curl http://localhost:8069");
            }

            e.printStackTrace();
        }
    }
}
