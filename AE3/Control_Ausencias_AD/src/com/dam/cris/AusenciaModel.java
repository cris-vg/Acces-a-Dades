package com.dam.cris;

import java.io.File;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class AusenciaModel {
	
	
	// menu Asignaturas
	
	public static void menuAusencias(List<Ausencia> ausencias, List<Alumno> alumnos, List<Asignatura> asignaturas, String rutaAusencias) throws Exception {
		Scanner scan = new Scanner(System.in);
		
		int opcion;
		
		do {
			 System.out.println("\n=== MENÚ AUSENCIAS ===");
	         System.out.println("1. Listar ausencias");
	         System.out.println("2. Añadir ausencias");
	         System.out.println("3. Modificar ausencias");
	         System.out.println("4. Eliminar ausencias");
	         System.out.println("0. Volver");
	         System.out.print("Opción: ");
	         opcion = Integer.parseInt(scan.nextLine());
	         

	         switch(opcion) {
	             case 1 : listarAusencias(ausencias);
	             break;
	             case 2 : 
	                 añadirAusenciaDesdeConsola(ausencias, alumnos, asignaturas, scan);
	                 guardarAusenciaEnXml(ausencias, rutaAusencias);
	                 break;
	                 
	          
	             
	             case 3 : 
	            	 System.out.println("Introduce el ID de la ausencia a modificar: ");
	            	 String idMod= scan.nextLine();
	            	 	updateAusenciaPorId(ausencias, idMod, scan);
	                 guardarAusenciaEnXml(ausencias, rutaAusencias); 
	                 break;
	              
	             
	             case 4 : 
	            	 System.out.println("Introduce el ID de la ausencia a eliminar: ");
	            	 String idDel= scan.nextLine();
	            	 eliminarAusenciaPorId(ausencias, idDel);
	            	 guardarAusenciaEnXml(ausencias, rutaAusencias); 
	            	 break;
	             
	             
	             case 0 : System.out.println("Volviendo al menú principal...");
	             break;
	             default: System.out.println("Opción inválida");
		
		
	         }

	     } while(opcion != 0);
	
	}

	// Listar Asignaturas
	
			public static void listarAusencias(List<Ausencia> ausencias) {
				if (ausencias.isEmpty()) {
					System.out.println("No hay ausencias registrados.");
				}else {
					System.out.println("\n***** LISTADO DE AUSENCIAS *****");
					for(Ausencia a : ausencias) {
						System.out.println(a.getId() + " - " + a.getAsignatura() + " - " + a.getAlumno() + " (" + a.getCurso() + ") " + a.getTipo() + " " + a.getHora() + " Justificada: " + a.isJustificadaStr());
					}
				}
			}
	

	// ==== METODO CRUD PARA AUSENCIAS ====

	// === LEER XML ===

	public static List<Ausencia> leerAusenciasDesdeXml(String rutaAusencias) throws Exception {
		List<Ausencia> ausencias = new ArrayList<>();
		File f = new File(rutaAusencias);
		if (!f.exists())
			return ausencias;

		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		DocumentBuilder db = dbf.newDocumentBuilder();
		Document doc = db.parse(f);
		doc.getDocumentElement().normalize();

		NodeList nl = doc.getElementsByTagName("Ausencia");
		for (int i = 0; i < nl.getLength(); i++) {
			Node n = nl.item(i);
			if (n.getNodeType() == Node.ELEMENT_NODE) {
				Element e = (Element) n;
				String id = e.getAttribute("id");
				String fechaHora = getText(e, "FechaHora");
				String asignatura = getText(e, "Asignatura");
				String  alumno = getText(e, "Alumno");
				boolean justificada = Boolean.parseBoolean(getText(e, "Justificada"));
				String tipo = getText(e, "Tipo");
				String curso = getText(e, "Curso");
				
				ausencias.add(new Ausencia(id, fechaHora, asignatura, alumno, justificada, tipo, curso));
				
			}

		}

		return ausencias;

	}

	// Ayuda para obtener texto del primer elemento con una etiqueta dentro de e.

	public static String getText(Element e, String tagName) {
		NodeList nl = e.getElementsByTagName(tagName);
		if (nl != null && nl.getLength() > 0) {
			Node n = nl.item(0);
			if (n != null) {
				return n.getTextContent();
			}

		}
		return "";
	}

	// === ESCRITURA EN XML ===

	public static void guardarAusenciaEnXml(List<Ausencia> ausencias, String rutaAusencias) throws Exception {
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		DocumentBuilder db = dbf.newDocumentBuilder();
		Document doc = db.newDocument();

		Element raiz = doc.createElement("Ausencias");
		doc.appendChild(raiz);

		for (Ausencia a : ausencias) {
			Element ausenciaE = doc.createElement("Ausencia");
			ausenciaE.setAttribute("id", a.getId());
			raiz.appendChild(ausenciaE);

			crearElemento(doc, ausenciaE, "FechaHora", a.getHora().toString());
			crearElemento(doc, ausenciaE, "Asignatura", a.getAsignatura());
			crearElemento(doc, ausenciaE, "Alumno", a.getAlumno());
			crearElemento(doc, ausenciaE, "Justificada", a.isJustificadaStr());
			crearElemento(doc, ausenciaE, "Tipo", a.getTipo());
			crearElemento(doc, ausenciaE, "Curso", a.getCurso());
		
		}

		TransformerFactory tf = TransformerFactory.newInstance();
		Transformer transformer = tf.newTransformer();
		// Propiedades de salida
		transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
				
		// Propiedad de indent amount para muchos transformadores (Xalan/Apache).
		transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
		transformer.setOutputProperty(OutputKeys.INDENT, "yes");
		transformer.setOutputProperty(OutputKeys.STANDALONE, "no");
		transformer.setOutputProperty(OutputKeys.VERSION, "1.0");

		DOMSource source = new DOMSource(doc);
		StreamResult result = new StreamResult(new File(rutaAusencias));
		transformer.transform(source, result);
		
		System.out.println("\n Archivo de ausencia guardado en: " + rutaAusencias);

	}
	private static void crearElemento(Document doc, Element padre, String nombre, String valor) {
		Element el = doc.createElement(nombre);
		el.setTextContent(valor == null ? "" : valor);
		padre.appendChild(el);
	}

	
	// CREAR ASIGNATURA POR CONSOLA

	public static void añadirAusenciaDesdeConsola(List<Ausencia> ausencias, List<Alumno> alumnos, List<Asignatura> asignaturas, Scanner scan) {
		

		System.out.println("== Añadir nueva ausencia == ");
		
		System.out.print("Id de la ausencia: ");
		String id= scan.nextLine().trim();
		
		//Mostrar alumnos disponibles
		System.out.println("\nSeleccione el alumno: ");
		for(int i = 0; i < alumnos.size(); i++) {
			System.out.println((i+1) + ". " + alumnos.get(i).getNombre());
		}
		int opcionAlumno = (Integer.parseInt(scan.nextLine().trim()) -1);
		String alumnoSeleccionado = alumnos.get(opcionAlumno).getNombre();
		
		//Mostrar asignaturas disponibles
		
		System.out.println("\nSeleccione la asignatura: ");
		for(int i = 0; i < asignaturas.size(); i++) {
			System.out.println((i + 1) + ": " + asignaturas.get(i).getNombre());
		}
		
		int opcionAsignatura = (Integer.parseInt(scan.nextLine().trim()) -1);
		String asignaturaSeleccionada = asignaturas.get(opcionAsignatura).getNombre();
		
		// introducir tipo y justificación
		
		System.out.println("\nTipo de ausencia (Retardo, Medico, Personal): ");
		String tipo = scan.nextLine().trim();
		
		System.out.println("¿Está justificada? (s/n): ");
		boolean justificada = scan.nextLine().trim().equalsIgnoreCase("s");
		
		System.out.println("¿Desea usar fecha y hora actual? (s/n): ");
		String respuesta = scan.nextLine().trim();
		String fechaProcesada = "";
		if(respuesta.equalsIgnoreCase("s")) {
			LocalDateTime fechaHora = LocalDateTime.now();
			fechaProcesada = fechaHora.getDayOfMonth() + "-" + fechaHora.getMonthValue() + "-" + fechaHora.getYear() 
							+ " (" + fechaHora.getHour()  + ":" + fechaHora.getMinute() + ")";
			
		}else { 
			System.out.println("Introduce fecha (dd-MM-yyyy)");
			fechaProcesada = scan.nextLine().trim();
			System.out.println("Introduce hora (HH:mm)");
			fechaProcesada += " (" + scan.nextLine().trim() + ")";
		}
		
		// obtener curso de la asignatura elegida
		
		String curso = asignaturas.get(opcionAsignatura).getCurso();
		
		Ausencia nueva = new Ausencia(id, fechaProcesada, asignaturaSeleccionada, alumnoSeleccionado, justificada, tipo, curso );
		ausencias.add(nueva);
		
		System.out.println("\nAusencia registrada correctamente.");


		// Llamar al método que comprueba el número de ausencias del alumno.
		verificarTopeAusencias(ausencias, alumnoSeleccionado, asignaturaSeleccionada);
		
		
		

}
	
	//método para comprobar el tope de ausencias.
	
	public static void verificarTopeAusencias(List<Ausencia> ausencias, String alumno, String asignatura) {
		int contador = 0;
		
		for( Ausencia a : ausencias) {
			if (a.getAlumno().equals(alumno) && a.getAsignatura().equals(asignatura) && !a.isJustificada()) {
				contador++;
			}
		}
		
		// compruebo el número total
		
		if(contador == 3) {
			System.out.println("Aviso: " + alumno + " ya tiene 3 ausencias no justificadas en " + asignatura + ".");
		}else if (contador == 5) {
			System.out.println("Alerta: " + alumno + " ha alcanzado el tope de 5 ausencias no justificadas en " + asignatura + ".");
		}else if (contador > 5) {
			System.out.println("Exceso: " + alumno + " supera el limite con  " + contador + " ausencias no justificadas en "  + asignatura + ".");
		}
	}
	
	
	
	
	// UPDATE ASIGNATURA POR ID

	public static void updateAusenciaPorId(List<Ausencia> ausencias, String id, Scanner scan) {
		for (Ausencia a : ausencias) {
			if (a.getId().equals(id)) {
				System.out
						.println("Modificanda ausencia " + a.getAlumno());
				System.out.println("Nuevo tipo (actura:  " + a.getTipo() + "): ");
				String tipo = scan.nextLine().trim();
				if (!tipo.isEmpty())
					a.setTipo(tipo);
				System.out.println("¿Está justificada? (true/false, actual: " + a.isJustificada() + "): ");
				String justificadaStr = scan.nextLine().trim();
				if(!justificadaStr.isEmpty())
					a.setJustificada(Boolean.parseBoolean(justificadaStr));
				System.out.println("¿Cambiar fecha y hora? (s/n): ");
				if(scan.nextLine().trim().equalsIgnoreCase("s")) {
					System.out.println("Introduce fecha (dd-MM-yyyy)");
					String fechaProcesada = scan.nextLine().trim();
					System.out.println("Introduce hora (HH:mm)");
					fechaProcesada += " (" + scan.nextLine().trim() + ")";
					a.setHora(fechaProcesada);
				}
				System.out.println("Ausencia actualizada.");
				return;
			}	
		}
		System.out.println("No se encotró la ausencia con ese ID.");
	}

	

	
	// DELETE AUSENCIA POR ID

		public static void eliminarAusenciaPorId(List<Ausencia> ausencias, String id) {
			Ausencia ausenciaAEliminar = null;
			
			
			for(Ausencia a: ausencias) {
				if(a.getId().equals(id)) {
					ausenciaAEliminar = a;
				}
			}
				
			if (ausenciaAEliminar != null) {
				ausencias.remove(ausenciaAEliminar);
				System.out.println("Ausencia eliminada: " + ausenciaAEliminar.getId() + " de fecha " + ausenciaAEliminar.getHora() + " para el alumno " + ausenciaAEliminar.getAlumno());
					
				} else {

					System.out.println("Asignatura no encontrada con ID: " + id);
				
				}
			
			
		}
		
		
	
	
	
	
}
