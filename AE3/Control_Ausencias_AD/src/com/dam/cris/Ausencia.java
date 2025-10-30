package com.dam.cris;

public class Ausencia {
	
	private String id;
	private String fechaHora;
	private String asignatura;
	private String alumno;
	private boolean justificada;
	private String tipo; // ejemplo "Retardo", "Medico", "Personal"
	private String curso;
	
	public Ausencia() {}

	public Ausencia(String id, String fechaHora, String asignatura, String alumno, boolean justificada, String tipo,
			String curso) {
		super();
		this.id = id;
		this.fechaHora = fechaHora;
		this.asignatura = asignatura;
		this.alumno = alumno;
		this.justificada = justificada;
		this.tipo = tipo;
		this.curso = curso;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getHora() {
		return fechaHora;
	}

	public void setHora(String fechaHora) {
		this.fechaHora = fechaHora;
	}

	public String getAsignatura() {
		return asignatura;
	}

	public void setAsignatura(String asignatura) {
		this.asignatura = asignatura;
	}

	public String getAlumno() {
		return alumno;
	}

	public void setAlumnoId(String alumno) {
		this.alumno = alumno;
	}

	public boolean isJustificada() {
		return justificada;
	}

	public void setJustificada(boolean justificada) {
		this.justificada = justificada;
	}

	public String getTipo() {
		return tipo;
	}

	public void setTipo(String tipo) {
		this.tipo = tipo;
	}

	public String getCurso() {
		return curso;
	}

	public void setCurso(String curso) {
		this.curso = curso;
	}

	@Override
	public String toString() {
		return "Ausencia [id=" + id + ", Hora=" + fechaHora + ", asignaturaId=" + asignatura + ", alumnoId="
				+ alumno + ", justificada=" + justificada + ", tipo=" + tipo + "]";
	}
	
	public String isJustificadaStr() {
		return this.justificada ? "Si" : "No";
	}
	
	
	

}
