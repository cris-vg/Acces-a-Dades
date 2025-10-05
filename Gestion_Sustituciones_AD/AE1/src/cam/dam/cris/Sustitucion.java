package cam.dam.cris;

public class Sustitucion {
	private String profesor, dia;
	private int hora, numSustituciones;
	
	public Sustitucion() {
	}
	public Sustitucion(String profesor, String dia, int hora, int numSustituciones) {
		this.profesor = profesor;
		this.dia = dia;
		this.hora = hora;
		this.numSustituciones = numSustituciones;
	}
	public String getProfesor() {
		return profesor;
	}
	public void setProfesor(String profesor) {
		this.profesor = profesor;
	}
	public String getDia() {
		return dia;
	}
	public void setDia(String dia) {
		this.dia = dia;
	}
	public int getHora() {
		return hora;
	}
	public void setHora(int hora) {
		this.hora = hora;
	}
	public int getNumSustituciones() {
		return numSustituciones;
	}
	public void setNumSustituciones(int numSustituciones) {
		this.numSustituciones = numSustituciones;
	}
	
	public void print() {
		System.out.println("DIA: "+this.dia+", HORA: "+String.valueOf(this.hora));
	}
	
	public void printNew() {
		System.out.println("GENERANDO SUSTITUCION {\n"
					   + "\tProfesor: " + this.getProfesor() + "\n"
					   + "\tDia: " + this.getDia() + "\n"
					   + "\tHora: " + this.getHora() + "\n"
					   + "\tSustituciones Acumulativas: " + this.getNumSustituciones() + "\n"
					   + "} en '.\\csv\\sustituciones.csv'");
		
	}
	
	public String getWrittenValue() {
		return this.getProfesor()+","+this.getDia()+","+this.getHora()+","+this.getNumSustituciones();
	}
}
