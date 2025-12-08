package com.dam.cris;

import jakarta.persistence.*;



@Entity
@Table(name = "trabajador")
public class Trabajador {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String nombre;

    @Column(nullable=false, unique=true)
    private String tarjeta;

    @Column(nullable=false)
    private String pin;

    private String cargo;
    private boolean activo = true;

    public Trabajador() {}

    public Trabajador(String nombre, String tarjeta, String pin, String cargo) {
        this.nombre = nombre;
        this.tarjeta = tarjeta;
        this.pin = pin;
        this.cargo = cargo;
        this.activo = true;
    }

    // getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTarjeta() { return tarjeta; }
    public void setTarjeta(String tarjeta) { this.tarjeta = tarjeta; }
    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    @Override
    public String toString() {
        return nombre + " (" + tarjeta + ")";
    }
}
