package com.dam.cris;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

import javax.xml.parsers.*;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.*;

public class Control_Main {

	public static void main(String[] args) throws Exception {
		// TODO Auto-generated method stub
		String rutaAlumnos = "C:\\Users\\PC\\Desktop\\Control_Ausencias\\Control_Ausencias_AD\\Alumnos.xml";
		String rutaAsignaturas = "C:\\Users\\PC\\Desktop\\Control_Ausencias\\Control_Ausencias_AD\\Asignaturas.xml";
		String rutaAusencias = "C:\\Users\\PC\\Desktop\\Control_Ausencias\\Control_Ausencias_AD\\Ausencias.xml";
		
		//verifico y creo si no existen
		
		crearArchivoSiNoExite(rutaAlumnos, "Alumnos");
		crearArchivoSiNoExite(rutaAsignaturas, "Asignaturas");
		crearArchivoSiNoExite(rutaAusencias, "Ausencias");
		
		//Leer archivos
		List<Alumno> alumnos = AlumnoModel.leerAlumnosDesdeXml(rutaAlumnos);
		List<Asignatura> asignaturas = AsignaturaModel.leerAsignaturasDesdeXml(rutaAsignaturas);
		List<Ausencia> ausencias = AusenciaModel.leerAusenciasDesdeXml(rutaAusencias);
		
		Scanner scan = new Scanner(System.in);
		int opcion;
		
		do {
			System.out.println("\n=== MENU PRINCIPAL ===");
			System.out.println("1. Gestionar Alumnos.");
			System.out.println("2. Gestionar Asignaturas.");
			System.out.println("3. Gestionar Ausencias.");
			System.out.println("0. Salir.");
			System.out.println("Opcion: ");
			opcion = Integer.parseInt(scan.nextLine());
			
			switch(opcion) {
			case 1: AlumnoModel.menuAlumnos(alumnos, rutaAlumnos, scan);
			break;
			case 2: AsignaturaModel.menuAsignaturas(asignaturas, rutaAsignaturas, scan);
			break;
			case 3: AusenciaModel.menuAusencias(ausencias, alumnos, asignaturas, rutaAusencias);
			break;
			case 0: System.out.println("Saliendo........");
			default: System.out.println("Opción no válida.");
			}
			
		}while(opcion != 0);
		
	

	}
	
	public static void crearArchivoSiNoExite(String ruta, String nombreRaiz) {
		File archivo = new File(ruta);
		if(!archivo.exists()) {
			try {
				DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
				DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
				Document doc = dBuilder.newDocument();
				
				// creo elemento raiz
				
				Element raiz = doc.createElement(nombreRaiz);
				doc.appendChild(raiz);
				
				// guardo el documento vacío
				
				TransformerFactory tf = TransformerFactory.newInstance();
				Transformer transformer = tf.newTransformer();
				transformer.setOutputProperty(OutputKeys.INDENT, "yes");
				transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
				
				DOMSource source = new DOMSource(doc);
				StreamResult result = new StreamResult(archivo);
				transformer.transform(source, result);
				
				System.out.println("Archivo creado desde cero: " + ruta);
				
				} catch (Exception e) {
					System.out.println("Error creando el archivo base: " + e.getMessage());
				}
		}
	}
	

 }
		
	




