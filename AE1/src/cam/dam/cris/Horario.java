package cam.dam.cris;

public class Horario {
 private String nombre, dia, grupo;
 private int hora;
 
 public Horario() {
 }
 
 public Horario(String nombre, String dia, String grupo, int hora) {
 	this.nombre = nombre;
 	this.dia = dia;
 	this.grupo = grupo;
 	this.hora = hora;
 }
 
public String getNombre() {
	return nombre;
}
public void setNombre(String nombre) {
	this.nombre = nombre;
}
public String getDia() {
	return dia;
}
public void setDia(String dia) {
	this.dia = dia;
}
public String getGrupo() {
	return grupo;
}
public void setGrupo(String grupo) {
	this.grupo = grupo;
}
public int getHora() {
	return hora;
}
public void setHora(int hora) {
	this.hora = hora;
}
 
public void print() {
	System.out.println(this.dia+","+String.valueOf(this.hora)+","+this.grupo);
}
}
