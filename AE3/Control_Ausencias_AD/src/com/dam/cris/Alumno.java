package com.dam.cris;

public class Alumno {
	
	private String id;
	private String nombre;
	private String fechaNacimiento;
	private String dni;
	private String correoTutor1;
	private String correoTutor2;
	private String nombreTutor1;
	private String nombreTutor2;
	
	
	public Alumno() {}
	public Alumno(String id, String nombre, String fechaNacimiento, String dni, String correoTutor1, String correoTutor2,
			String nombreTutor1, String nombreTutor2) {
	
		this.id = id;
		this.nombre = nombre;
		this.fechaNacimiento = fechaNacimiento;
		this.dni = dni;
		this.correoTutor1 = correoTutor1;
		this.correoTutor2 = correoTutor2;
		this.nombreTutor1 = nombreTutor1;
		this.nombreTutor2 = nombreTutor2;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public String getFechaNacimiento() {
		return fechaNacimiento;
	}
	public void setFechaNacimiento(String fechaNacimiento) {
		this.fechaNacimiento = fechaNacimiento;
	}
	public String getDni() {
		return dni;
	}
	public void setDni(String dni) {
		this.dni = dni;
	}
	public String getCorreoTutor1() {
		return correoTutor1;
	}
	public void setCorreoTutor1(String correoTutor1) {
		this.correoTutor1 = correoTutor1;
	}
	public String getCorreoTutor2() {
		return correoTutor2;
	}
	public void setCorreoTutor2(String correoTutor2) {
		this.correoTutor2 = correoTutor2;
	}
	public String getNombreTutor1() {
		return nombreTutor1;
	}
	public void setNombreTutor1(String nombreTutor1) {
		this.nombreTutor1 = nombreTutor1;
	}
	public String getNombreTutor2() {
		return nombreTutor2;
	}
	public void setNombreTutor2(String nombreTutor2) {
		this.nombreTutor2 = nombreTutor2;
	}
	@Override
	public String toString() {
		return "Alumno [id=" + id + ", nombre=" + nombre + ", dni=" + dni + "]";
	}
	
	
	

}
