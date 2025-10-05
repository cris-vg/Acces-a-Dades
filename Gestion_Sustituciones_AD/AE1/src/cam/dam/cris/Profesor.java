package cam.dam.cris;

public class Profesor {
	private String nombre;
	private int sustituciones;
	public Profesor() {
	}
	public Profesor(String nombre) {
		this.nombre = nombre;
		this.sustituciones = 0;
	}
	public Profesor(String nombre, int sustituciones) {
		this.nombre = nombre;
		this.sustituciones = sustituciones;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public int getSustituciones() {
		return sustituciones;
	}
	public void setSustituciones(int sustituciones) {
		this.sustituciones = sustituciones;
	}
	public void print() {
		System.out.println("NOMBRE: " + this.nombre + " - SUSTITUCIONES: " + this.sustituciones);
	}
	
}
