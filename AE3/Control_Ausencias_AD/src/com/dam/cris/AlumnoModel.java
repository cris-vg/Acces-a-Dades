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

public class AlumnoModel {
	
	
	// menu Alumnos
	
	public static void menuAlumnos(List<Alumno> alumnos, String rutaAlumnos, Scanner scan) throws Exception {
	
	int opcion;
	
	do {
		 System.out.println("\n=== MENÚ ALUMNOS ===");
         System.out.println("1. Listar alumnos");
         System.out.println("2. Añadir alumnos");
         System.out.println("3. Modificar alumnos");
         System.out.println("4. Eliminar alumnos");
         System.out.println("0. Volver");
         System.out.print("Opción: ");
         opcion = Integer.parseInt(scan.nextLine());
         

         switch(opcion){
             case 1 : listarAlumnos(alumnos);
             break;
             case 2 : 
            	 		añadirAlumnosDesdeConsola(alumnos, scan);
            	 		guardarAlumnosEnXml(alumnos, rutaAlumnos); 
                
             break;
             case 3 : 
            	 System.out.println("Introduce el ID del alumno a modificar: ");
            	 String idMod= scan.nextLine();
                 updateAlumnosPorId(alumnos, idMod, scan);
                 guardarAlumnosEnXml(alumnos, rutaAlumnos); 
                 
             break;
             case 4 : 
              	 System.out.println("Introduce el ID del alumno a eliminar: ");
            	 String idDel= scan.nextLine();
            	 eliminarAlumnoPorId(alumnos, idDel);
                 guardarAlumnosEnXml(alumnos, rutaAlumnos); 
                 
             break;
             case 0 : System.out.println("Volviendo al menú principal...");
             break;
             
             default: System.out.println("Opción inválida");
         }
         

     } while(opcion != 0);
	
	}

	//Listar Alumnos
	
	public static void listarAlumnos(List<Alumno> alumnos) {
		if (alumnos.isEmpty()) {
			System.out.println("No hay alumnos registrados.");
		}else {
			System.out.println("\n***** LISTADO DE ALUMNOS *****");
			for(Alumno a : alumnos) {
				System.out.println(a.getId() + " - " + a.getNombre() + "(" + a.getDni() + " - " + a.getFechaNacimiento() +")");
			}
		}
	}

	// ==== METODO CRUD PARA ALUMNOS ====

	// ===LEER===

	public static List<Alumno> leerAlumnosDesdeXml(String rutaAlumnos) throws Exception {
		List<Alumno> alumnos = new ArrayList<>();
		File f = new File(rutaAlumnos);
		if (!f.exists())
			return alumnos;

		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		DocumentBuilder db = dbf.newDocumentBuilder();
		Document doc = db.parse(f);
		doc.getDocumentElement().normalize();

		NodeList nl = doc.getElementsByTagName("Alumno");
		for (int i = 0; i < nl.getLength(); i++) {
			Node n = nl.item(i);
			if (n.getNodeType() == Node.ELEMENT_NODE) {
				Element e = (Element) n;
				Alumno a = elementToAlumno(e);
				alumnos.add(a);
			}

		}

		return alumnos;

	}

	// Para convertir un Element <Alumno> en un objeto Alumno.

	private static Alumno elementToAlumno(Element e) {
		String id = e.getAttribute("id");
		String nombre = getText(e, "Nombre");
		String dni = getText(e, "Dni");
		String fechaNacimiento = getText(e, "FechaNacimiento");
		String correoTutor1 = getText(e, "CorreoTutor1");
		String correoTutor2 = getText(e, "CorreoTutor2");
		String nombreTutor1 = getText(e, "NombreTutor1");
		String nombreTutor2 = getText(e, "NombreTutor2");

		return new Alumno(id, nombre, fechaNacimiento, dni, correoTutor1, correoTutor2, nombreTutor1, nombreTutor2);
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

	public static void guardarAlumnosEnXml(List<Alumno> alumnos, String rutaAlumnos) throws Exception {
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		DocumentBuilder db = dbf.newDocumentBuilder();
		Document doc = db.newDocument();

		Element raiz = doc.createElement("Alumnos");
		doc.appendChild(raiz);

		for (Alumno a : alumnos) {
			Element alumnoE = doc.createElement("Alumno");
			alumnoE.setAttribute("id", a.getId());

			crearElemento(doc, alumnoE, "Nombre", a.getNombre());
			crearElemento(doc, alumnoE, "Dni", a.getDni());
			crearElemento(doc, alumnoE, "FechaNacimiento", a.getFechaNacimiento());
			crearElemento(doc, alumnoE, "CorreoTutor1", a.getCorreoTutor1());
			crearElemento(doc, alumnoE, "CorreoTutor2", a.getCorreoTutor2());
			crearElemento(doc, alumnoE, "NombreTutor1", a.getNombreTutor1());
			crearElemento(doc, alumnoE, "NombreTutor2", a.getNombreTutor2());

			raiz.appendChild(alumnoE);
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
		StreamResult result = new StreamResult(new File(rutaAlumnos));
		transformer.transform(source, result);

	}

	private static void crearElemento(Document doc, Element padre, String nombre, String valor) {
		Element el = doc.createElement(nombre);
		el.setTextContent(valor == null ? "" : valor);
		padre.appendChild(el);
	}

	// CREAR ALUMNOS POR CONSOLA

	public static void añadirAlumnosDesdeConsola(List<Alumno> alumnos, Scanner scan) {
		

		System.out.println("¿Cuántos alumnos quieres añadir?: ");
		int n = Integer.parseInt(scan.nextLine());
		

		for (int i = 1; i <= n; i++) {

			System.out.println("Alumno " + i + ":");
			System.out.println("Id: ");
			String id = scan.nextLine();
			System.out.println("Nombre: ");
			String nombre = scan.nextLine();
			System.out.println("Dni: ");
			String dni = scan.nextLine();
			System.out.println("FechaNacimiento (YYYY-MM-DD): ");
			String fn = scan.nextLine();
			System.out.println("Correo Tutor1: ");
			String c1 = scan.nextLine();
			System.out.println("Correo Tutor2: ");
			String c2 = scan.nextLine();
			System.out.println("Nombre Tutor1:: ");
			String t1 = scan.nextLine();
			System.out.println("Nombre Tutor2: ");
			String t2 = scan.nextLine();

			Alumno a = new Alumno(id, nombre, dni, fn, c1, c2, t1, t2);
			alumnos.add(a);
		}
		
	}

	// UPDATE ALUMNOS POR ID

	public static boolean updateAlumnosPorId(List<Alumno> alumnos, String id, Scanner scan) {
		for (Alumno a : alumnos) {
			if (a.getId().equals(id)) {
				System.out.println("Modificando alumno " + a.getNombre() + "(deja vacio para mantener el valor actual)");
				System.out.println("Nuevo nombre [" + a.getNombre() + "]: ");
				String nombre = scan.nextLine();
				if (!nombre.isEmpty())
					a.setNombre(nombre);

				System.out.println("Nuevo DNI [" + a.getDni() + "]:");
				String dni = scan.nextLine();
				if (!dni.isEmpty())
					a.setDni(dni);
				System.out.println("Nueva Fecha nacimiento [" + a.getFechaNacimiento() + "]:");
				String fn = scan.nextLine();
				if (!fn.isEmpty())
					a.setFechaNacimiento(fn);
				System.out.println("Correo Tutor1 [" + a.getCorreoTutor1() + "]:");
				String ct1 = scan.nextLine();
				if (!ct1.isEmpty())
					a.setCorreoTutor1(ct1);
				System.out.println("Correo Turor2[" + a.getCorreoTutor2() + "]:");
				String ct2 = scan.nextLine();
				if (!ct2.isEmpty())
					a.setCorreoTutor2(ct2);
				System.out.println("Nombre Tutor1 [" + a.getNombreTutor1() + "]:");
				String nt1 = scan.nextLine();
				if (!nt1.isEmpty())
					a.setDni(nt1);
				System.out.println("Nombre Tutor2 [" + a.getNombreTutor2() + "]:");
				String nt2 = scan.nextLine();
				if (!nt2.isEmpty())
					a.setDni(nt2);

				System.out.println("Alumno actualizado.");
				return true;
			}
		}

		System.out.println("Alumno no encontrado con ID: " + id);
		return false;
	}

	// DELETE ALUMNOS POR ID

	public static void eliminarAlumnoPorId(List<Alumno> alumnos, String id) {
		
		Alumno alumnoAEliminar = null;
		
		for (Alumno a : alumnos) {
			if(a.getId().equals(id)) {
				alumnoAEliminar = a;
			}
		}
		
		if (alumnoAEliminar != null) {
			alumnos.remove(alumnoAEliminar);
			System.out.println("Alumno eliminado: " + alumnoAEliminar.getNombre());
			
		} else {

			System.out.println("Alumno no encontrada con ID: " + id);
			
		}
			
		}
			
		
}
