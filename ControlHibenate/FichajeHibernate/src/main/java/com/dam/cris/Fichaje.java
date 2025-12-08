package com.dam.cris;

import jakarta.persistence.*;


import java.time.LocalDateTime;

@Entity
@Table(name = "fichaje")
public class Fichaje {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    private Trabajador trabajador;

    private LocalDateTime timestamp;

    // nota (puedes usar para ENTRADA/SALIDA o comentarios)
    private String nota;

    public Fichaje() {}

    public Fichaje(Trabajador trabajador, LocalDateTime timestamp, String nota) {
        this.trabajador = trabajador;
        this.timestamp = timestamp;
        this.nota = nota;
    }

    // getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Trabajador getTrabajador() { return trabajador; }
    public void setTrabajador(Trabajador trabajador) { this.trabajador = trabajador; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public String getNota() { return nota; }
    public void setNota(String nota) { this.nota = nota; }
}