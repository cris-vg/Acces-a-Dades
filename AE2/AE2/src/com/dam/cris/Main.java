package com.dam.cris;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

	public static void main(String[] args) {
		try {
			File rubrica = new File("rubrica.txt");
			FileReader fr = new FileReader(rubrica);
			BufferedReader br = new BufferedReader(fr);
			
			String lineaRubrica = br.readLine();
			String[] puntuaciones = lineaRubrica.split(";");
			lineaRubrica = br.readLine();
			String[] requisitos = lineaRubrica.split(";");
			
			br.close();
			fr.close();
			
			
			Scanner scan = new Scanner(System.in);
			
			//Introduce cantidad preguntas
			System.out.println("Introduce la cantidad de preguntas a evaluar: ");
			int preguntas = scan.nextInt();
			scan.nextLine();
			
			//Recorremos todos los alumnos
			ArrayList<Alumno> alumnos = new ArrayList<Alumno>();
			File nombres = new File("nombres.txt");
			fr = new FileReader(nombres);
			br = new BufferedReader(fr);
			
			String nombre = br.readLine();
			while (nombre != null) {
				String[] nombreSplit = nombre.split(";");
				Alumno alumno = new Alumno(nombreSplit[0], nombreSplit[1], nombreSplit[2]);
				
				System.out.println("Vas a evaluar a " + alumno.getPrettyNombre());
				
				for (int i = 1; i <= preguntas; i++) {
					
					System.out.println("Pregunta " + i);
					for (int j = 1; j <= puntuaciones.length; j++) {
						System.out.println("\t" + j + ". " + puntuaciones[j-1] + " - " + requisitos[j-1]);
					}
					
					int index;
					while (true) {
						System.out.println("Introduce un valor válido: ");
						String indexRes = scan.nextLine();
						try {
							index = Integer.valueOf(indexRes) - 1;
							if ((index + 1) > 0 && index < puntuaciones.length) break;
							else System.out.println(">> Valor no válido <<"); //No es opcion elegible
						} catch (NumberFormatException e) {
							System.out.println(">> Valor no válido <<"); //No es numero
						}
					}
					
					alumno.addNota(puntuaciones[index]);
				}
				alumnos.add(alumno);
				nombre = br.readLine();
			}
			
			br.close();
			fr.close();
			
			FileWriter fw = new FileWriter(nombres);
			
			String cad = ""; 
			for (Alumno a: alumnos) {
				cad += a.getAlumnoFinal() + "\n";
			}
			
			fw.write(cad);
			
			fw.close();
			
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

}
