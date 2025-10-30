package com.dam.cris;

import java.io.File;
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

public class AsignaturaModel {
	
	
	// menu Asignaturas
	
		public static void menuAsignaturas(List<Asignatura> asignaturas, String rutaAsignaturas, Scanner scan) throws Exception {
			
			
			int opcion;
			
			do {
				 System.out.println("\n=== MENÚ ASIGNATURAS ===");
		         System.out.println("1. Listar asignaturas");
		         System.out.println("2. Añadir asignaturas");
		         System.out.println("3. Modificar asignaturas");
		         System.out.println("4. Eliminar asignaturas");
		         System.out.println("0. Volver");
		         System.out.print("Opción: ");
		         opcion = Integer.parseInt(scan.nextLine());
		         

		         switch(opcion) {
		             case 1 : listarAsignaturas(asignaturas);
		             break;
		             case 2 : 
		            	 		añadirAsignaturaDesdeConsola(asignaturas, scan);
		            	 		guardarAsignaturaEnXml(asignaturas, rutaAsignaturas); 
		            	 		break;
		                 
		             
		             case 3 : 
		            	 System.out.println("Introduce el ID de la asignatura a modificar: ");
		            	 String idMod= scan.nextLine();
		                 updateAsignaturaPorId(asignaturas, idMod, scan);
		                 guardarAsignaturaEnXml(asignaturas, rutaAsignaturas);
		                 break;
		              
		             
		             case 4 : 
		            	 System.out.println("Introduce el ID de la asignatura a eliminar: ");
		            	 String idDel= scan.nextLine();
		            	 eliminarAsignaturaPorId(asignaturas, idDel);
		                 guardarAsignaturaEnXml(asignaturas, rutaAsignaturas);
		                 break;
		               
		             
		             case 0 : System.out.println("Volviendo al menú principal...");
		             break;
		             default: System.out.println("Opción inválida");
			
			
		         }

		     } while(opcion != 0);
		
		}
		
		
		// Listar Asignaturas
		
				public static void listarAsignaturas(List<Asignatura> asignaturas) {
					if (asignaturas.isEmpty()) {
						System.out.println("No hay asignaturas registradas.");
					}else {
						System.out.println("\n***** LISTADO DE ASIGNATURAS *****");
						for(Asignatura a : asignaturas) {
							System.out.println(a.getId() + " - " + a.getNombre() + " (" + a.getCurso() + ") " + a.getProfesor());
						}
					}
				}
		
	

	// ==== METODO CRUD PARA ASIGNATURAS ====

	// === LEER XML ===

	public static List<Asignatura> leerAsignaturasDesdeXml(String rutaAsignaturas) throws Exception {
		List<Asignatura> asignaturas = new ArrayList<>();
		File f = new File(rutaAsignaturas);
		if (!f.exists())
			return asignaturas;

		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		DocumentBuilder db = dbf.newDocumentBuilder();
		Document doc = db.parse(f);
		doc.getDocumentElement().normalize();

		NodeList nl = doc.getElementsByTagName("Asignatura");
		for (int i = 0; i < nl.getLength(); i++) {
			Node n = nl.item(i);
			if (n.getNodeType() == Node.ELEMENT_NODE) {
				Element e = (Element) n;
				Asignatura a = elementToAsignatura(e);
				asignaturas.add(a);
			}

		}

		return asignaturas;

	}

	// Para convertir un Element <Asignatura> en un objeto Alumno.

	private static Asignatura elementToAsignatura(Element e) {
		String id = e.getAttribute("id");
		String nombre = getText(e, "Nombre");
		String curso = getText(e, "Curso");
		String horasStr = getText(e, "Horas");
		int horas = 0;
		try {
			horas = Integer.parseInt(horasStr.trim());
		} catch (NumberFormatException ex) {
			System.out.println("Error.....");
		}
		String profesorImparte = getText(e, "ProfesorImparte");

		return new Asignatura(id, nombre, curso, horas, profesorImparte);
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

	public static void guardarAsignaturaEnXml(List<Asignatura> asignaturas, String rutaAsignaturas) throws Exception {
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		DocumentBuilder db = dbf.newDocumentBuilder();
		Document doc = db.newDocument();

		Element raiz = doc.createElement("Asignaturas");
		doc.appendChild(raiz);

		for (Asignatura a : asignaturas) {
			Element asignaturaE = doc.createElement("Asignatura");
			asignaturaE.setAttribute("id", a.getId());

			crearElemento(doc, asignaturaE, "Nombre", a.getNombre());
			crearElemento(doc, asignaturaE, "Curso", a.getCurso());
			crearElemento(doc, asignaturaE, "Horas", String.valueOf(a.getHoras()));
			crearElemento(doc, asignaturaE, "Profesor", a.getProfesor());
			

			raiz.appendChild(asignaturaE);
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
		StreamResult result = new StreamResult(new File(rutaAsignaturas));
		transformer.transform(source, result);
	}
	private static void crearElemento(Document doc, Element padre, String nombre, String valor) {
		Element el = doc.createElement(nombre);
		el.setTextContent(valor == null ? "" : valor);
		padre.appendChild(el);
	}

	
	// CREAR ASIGNATURA POR CONSOLA

	public static void añadirAsignaturaDesdeConsola(List<Asignatura> asignaturas, Scanner scan) {
		

		System.out.println("¿Cuántas asignaturas quieres añadir?: ");
		int n = Integer.parseInt(scan.nextLine());

		for (int i = 1; i <= n; i++) {

			System.out.println("Asignatura " + i + ":");
			System.out.println("Id: ");
			String id = scan.nextLine();
			System.out.println("Nombre: ");
			String nombre = scan.nextLine();
			System.out.println("Curso: ");
			String curso = scan.nextLine();
			System.out.println("Horas: ");
			int horas = Integer.parseInt(scan.nextLine());
			System.out.println("Profesor: ");
			String profesor = scan.nextLine();
		

			Asignatura a = new Asignatura(id, nombre, curso, horas, profesor);
			asignaturas.add(a);
		}
	
	}
	
	
	
	// UPDATE ASIGNATURA POR ID

	public static boolean updateAsignaturaPorId(List<Asignatura> asignaturas, String id, Scanner scan) {
		for (Asignatura a : asignaturas) {
			if (a.getId().equals(id)) {
				System.out
						.println("Modificanda asignatura " + a.getNombre() + "(deja vacio para mantener el valor actual)");
				System.out.println("Nuevo nombre [" + a.getNombre() + "]: ");
				String nombre = scan.nextLine();
				if (!nombre.isEmpty())
					a.setNombre(nombre);

				System.out.println("Nuevo Curso [" + a.getCurso() + "]:");
				String curso = scan.nextLine();
				if (!curso.isEmpty())
					a.setCurso(curso);
				System.out.println("Número horas [" + a.getHoras() + "]:");
				String horasStr = scan.nextLine();
				int horas = 0;
				try {
					horas = Integer.parseInt(horasStr.trim());
				}catch (NumberFormatException ex) {
					System.out.println("Error....");
				}
				a.setHoras(horas);
				
				System.out.println("Profesor que imparte [" + a.getProfesor() + "]:");
				String profesor = scan.nextLine();
				if (!profesor.isEmpty())
					a.setProfesor(profesor);
				

				System.out.println("Asignatura actualizada.");
				return true;
			}
		}

		System.out.println("Asignatura no encontrada con ID: " + id);
		return false;
	} 

	
	// DELETE ASIGNATURA POR ID

		public static void eliminarAsignaturaPorId(List<Asignatura> asignaturas, String id) {
			Asignatura asignaturaAEliminar = null;
			
			
			for(Asignatura a: asignaturas) {
				if(a.getId().equals(id)) {
					asignaturaAEliminar = a;
				}
			}
				
			if (asignaturaAEliminar != null) {
				asignaturas.remove(asignaturaAEliminar);
				System.out.println("Asignatura eliminada: " + asignaturaAEliminar.getNombre());
					
				} else {

					System.out.println("Asignatura no encontrada con ID: " + id);
					
				}
			
			
		}

	
	
}
