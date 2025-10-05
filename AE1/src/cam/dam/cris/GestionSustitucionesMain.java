package cam.dam.cris;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Scanner;

public class GestionSustitucionesMain {

	private static ArrayList<ArrayList<Horario>> horariosProfesores = new ArrayList<ArrayList<Horario>>();

	public static void main(String[] args) {
		
		File directorio = new File("csv");
		if (directorio.listFiles().length > 0) {

			Scanner scan = new Scanner(System.in);
			ArrayList<String> csvs = new ArrayList<String>();
			
			for (File f : directorio.listFiles()) {
				if (f.getName().endsWith(".csv") && !f.getName().startsWith("sustituciones")) {
					csvs.add(f.getAbsolutePath());
				}
			}
			
			horariosProfesores = new ArrayList<ArrayList<Horario>>();
			
			for (String csv : csvs) {
				horariosProfesores.add(getHorariosDeTexto(leerCsv(csv)));	
			}
			
			// < NO TOCAR NADA DE ARRIBA :3 >
			
			String option = "0";
			
			do {
				System.out.println("\n1.Crear sustitucion\n2.Consultar sustituciones de profesor\n3.Ranking de sustituciones\n0.Salir");
				option = scan.nextLine();
				switch (option) { //MENU PRINCIPAL (GENERAR SUST. / CONSULTAR SUST. PROF. / RANKING)
				case "1": //GENEAR SUSTITUCION
					System.out.println("Introduce el nombre del profesor ausente:");
					String profesor = scan.nextLine();
					System.out.println("Introduce el dia de la semana: (lunes, martes...)");
					String dia = scan.nextLine();
					String hora = "";
					int horaNum;
					while (true) {
						System.out.println("Introduce la hora de la clase:");
						hora = scan.nextLine();
						try {
							horaNum = Integer.parseInt(hora);
							break;
						} catch(Exception e) {
							System.out.println("! ! Introduce un valor válido ! !");
						}
					}
					
					
					String option2 = "0";
					
					do {
						System.out.println("\n1.Consultar horarios de todos los profesores (CSV)\n2.Detectar profesores con la franja libre (dia:"+dia+"-hora:"+hora+")\n3.Asignar profesor a sustitucion\n0.Salir");
						option2 = scan.nextLine();
						switch (option2) { //GENERANDO SUSTITUCION (CONSULTAR HORARIOS PROF / LISTADO PROFESORES LIBRE [prioriza el que tiene menos sust.] )
						case "1": //CONSULTAR HORARIOS DE TODOS LOS PROFESORES
							for (ArrayList<Horario> horariosProfesor : horariosProfesores) {
								System.out.println("\nNOMBRE: "+horariosProfesor.get(0).getNombre()+"\nDIA\tHORA\tGRUPO");
								for(Horario horario : horariosProfesor) {
									horario.print();
								}
							}
							break;
						case "2": //LISTADO DE PROFESORES CON LA FRANJA LIBRE

							ArrayList<Profesor> profesoresLibres = getProfesoresLibres(profesor, dia, horaNum);
							
							profesoresLibres.sort(Comparator.comparingInt(Profesor::getSustituciones));
							
							System.out.println("LISTADO DE PROFESORES LIBRES:");
							for (Profesor p : profesoresLibres) {
								p.print();
							}
							
							break;
						case "3":
							System.out.println("Inserta el profesor que hará la sustitución (dia:"+dia+"-hora:"+hora+") {");
							int i = 0;
							for (Profesor p : getProfesores()) {
								String estado = " ¡¡ NO LIBRE !!";
								for (Profesor p2 : getProfesoresLibres(profesor, dia, horaNum)) {
									if (p.getNombre().equals(p2.getNombre())) {
										estado = "";
									}
								}
								i++;
								System.out.println(i + ". " + p.getNombre() + estado);
							}
							System.out.println("} (Introduce cualquier otro valor para cancelar la operación)");
							String profSelect = scan.nextLine();
							try {
								i = Integer.valueOf(profSelect);
							} catch (Exception e) {
								System.out.println("Valor no válido, se cancela la operación\n");
								i = 0;
							}
							if (i != 0) {
								Profesor profesorSeleccionado = getProfesores().get(i-1);
								
								Sustitucion nuevaSustitucion = new Sustitucion(
										profesorSeleccionado.getNombre(),
										dia,
										horaNum,
										profesorSeleccionado.getSustituciones()+1
										);
								
								nuevaSustitucion.printNew();
								insertarSustitucion(nuevaSustitucion);
								option2 = "0";
							}
							break;
						default: 
							System.out.println("Volviendo al menú...\n");
						}
					} while (!option2.equals("0"));
					
					break;
				case "2": //CONSULTAR SUSTITUCIONES DE PROFESOR
					System.out.println("Introduce el profesor a consultar {");
					int i = 0;
					for (Profesor p : getProfesores()) {
						System.out.println(i + ". " + p.getNombre());
						i++;
					}
					System.out.println("}");
					String profSelect = scan.nextLine();
					try {
						i = Integer.valueOf(profSelect);
					} catch (Exception e) {
						System.out.println("Valor no válido, se selecciona el primero");
						i = 0;
					}
					Profesor profesorSeleccionado = getProfesores().get(i);
					
					System.out.println("MOSTRANDO SUSTITUCIONES DE '" + profesorSeleccionado.getNombre() + "' (" + profesorSeleccionado.getSustituciones() + "):");
					for (Sustitucion s : getSustituciones()) {
						if (profesorSeleccionado.getNombre().equals(s.getProfesor())) {
							s.print();
						}
					}
					System.out.println();
					
					break;
				case "3": //RANKING DE PROFESORES POR SUSTITUCIONES [Prioriza el que tiene más sust. realizadas]
						ArrayList<Profesor> profesoresRanKing = getProfesores();
						
						profesoresRanKing.sort(Comparator.comparingInt(Profesor::getSustituciones).reversed());
						
						System.out.println("RANKING SUSTITUCIONES PROFESORES");
						for(Profesor pr : profesoresRanKing) {
							pr.print();
						}
					break;
				default: 
					System.out.println("\nBye bye :3");
				}
				
			} while (!option.equals("0"));
			
		}else

	{
		System.out.println("No hay archivos en la carpeta 'csv' del proyecto con los que trabajar");
	}
	}

	public static String leerCsv(String archivo) {
		String contenido = "";
		File f = new File(archivo);
		FileReader fr = null;
		BufferedReader br = null;
		try {
			fr = new FileReader(f);
			br = new BufferedReader(fr);

			String linea;
			while ((linea = br.readLine()) != null) {
				contenido += (linea + "\n");
			}

		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} finally {
			try {
				if (br != null)
					br.close();
				if (fr != null)
					fr.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
			return contenido;

		}

	}

	public static ArrayList<Horario> getHorariosDeTexto(String contenido) {
		ArrayList<Horario> horarios = new ArrayList<Horario>();

		String[] rows = contenido.split("\n");
		for (String row : rows) {
			String[] valores = row.split(",");
			horarios.add(new Horario(valores[0], valores[1], valores[3], Integer.parseInt(valores[2])));
		}

		return horarios;
	}

	public static ArrayList<Sustitucion> getSustitucionesDeTexto(String contenido) {
		ArrayList<Sustitucion> sustituciones = new ArrayList<Sustitucion>();

		String[] rows = contenido.split("\n");
		for (String row : rows) {
			String[] valores = row.split(",");
			sustituciones.add(new Sustitucion(valores[0], valores[1], Integer.parseInt(valores[2]),
					Integer.parseInt(valores[3])));
		}

		return sustituciones;
	}

	public static ArrayList<Profesor> getProfesores() {
		ArrayList<Profesor> profesores = new ArrayList<Profesor>();

		for (ArrayList<Horario> horariosProfesor : horariosProfesores) {
			profesores.add(new Profesor(horariosProfesor.get(0).getNombre()));
		}
		for (Profesor prof : profesores) {
			for (Sustitucion sust : getSustituciones()) {
				if (prof.getNombre().equals(sust.getProfesor())) {
					prof.setSustituciones(sust.getNumSustituciones());
				}
			}
		}
		return profesores;
	}

	public static ArrayList<Profesor> getProfesoresLibres(String profesorASustituir, String dia, int hora) {
		ArrayList<Profesor> profesoresLibres = new ArrayList<Profesor>();
		
		for (ArrayList<Horario> horariosProfesor : horariosProfesores) {
			for (Profesor prof : getProfesores()) {
				if (!simplificarString(prof.getNombre()).equals(simplificarString(profesorASustituir)) && prof.getNombre().equals(horariosProfesor.get(0).getNombre())) {
					for (Horario horario : horariosProfesor) {
						if (simplificarString(horario.getDia()).equals(simplificarString(dia)) && horario.getHora() == Integer.valueOf(hora) && horario.getGrupo().equals("LIBRE")) {
							profesoresLibres.add(prof);
						}
					}
				}
			}
		}
		
		return profesoresLibres;
	}
	
	public static ArrayList<Sustitucion> getSustituciones() {
		return getSustitucionesDeTexto(leerCsv("csv\\sustituciones.csv"));
	}

	public static void insertarSustitucion (Sustitucion nuevaSustitucion) {
		
		File archivo = new File("csv\\sustituciones.csv");
		
		try (FileWriter fw = new FileWriter(archivo, true)) {
			fw.write(System.lineSeparator() + nuevaSustitucion.getWrittenValue());
			fw.close();
			System.out.println("(El archivo se ha actualizado correctamente)");
		} catch (IOException e) {
			e.printStackTrace();
			System.out.println("(Ha habido algún error al actualizar el archivo)");
		}
		
	}

	public static String simplificarString (String cadena) {
		return cadena.toLowerCase()
					 .replaceAll("à", "a")
					 .replaceAll("á", "a")
					 .replaceAll("è", "e")
					 .replaceAll("é", "e")
					 .replaceAll("ì", "i")
					 .replaceAll("í", "i")
					 .replaceAll("ò", "o")
					 .replaceAll("ó", "o")
					 .replaceAll("ù", "u")
					 .replaceAll("ú", "u");
	}
}
