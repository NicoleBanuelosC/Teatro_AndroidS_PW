package com.example.teatropleasantville;

public class Obra {
    private int id_obra;
    private String titulo;
    private String autor;
    private String tipo;
    private int numero_actos;

    public Obra(int id_obra, String titulo, String autor, String tipo, int numero_actos) {
        this.id_obra = id_obra;
        this.titulo = titulo;
        this.autor = autor;
        this.tipo = tipo;
        this.numero_actos = numero_actos;
    }//public obra

    // Getters
    public int getId_obra() { return id_obra; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getTipo() { return tipo; }
    public int getNumero_actos() { return numero_actos; }
}//class obra 