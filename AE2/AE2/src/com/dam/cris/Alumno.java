package com.dam.cris;

import java.util.ArrayList;

public class Alumno {
	private String nombre, ap1, ap2;
	private ArrayList<String> resultados;
	
	public Alumno() {}
	
	public Alumno(String nombre, String ap1, String ap2) {
		this.nombre = nombre;
		this.ap1 = ap1;
		this.ap2 = ap2;
		this.resultados = new ArrayList<String>();
	}
	
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public String getAp1() {
		return ap1;
	}
	public void setAp1(String ap1) {
		this.ap1 = ap1;
	}
	public String getAp2() {
		return ap2;
	}
	public void setAp2(String ap2) {
		this.ap2 = ap2;
	}
	public ArrayList<String> getResultados() {
		return resultados;
	}
	public void setResultados(ArrayList<String> resultados) {
		this.resultados = resultados;
	}
	
	public void addNota(String nota) {
		this.resultados.add(nota);
	}
	
	public String getPrettyNombre() {
		return this.nombre + " " + this.ap1 + " " + this.ap2;
	}
	
	public String getAlumnoFinal() {
		String cadena = nombre+";"+ap1+";"+ap2;
		for (String r : resultados) {
			cadena += (";"+r);
		}
		return cadena;
	}
}
