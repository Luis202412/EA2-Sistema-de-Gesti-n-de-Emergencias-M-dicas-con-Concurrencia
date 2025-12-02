package com.emergencias.model;

public enum Gravedad {
    CRITICO(100, "Crítico"),
    GRAVE(75, "Grave"),
    MODERADO(50, "Moderado"),
    LEVE(25, "Leve");

    private final int puntaje;
    private final String descripcion;

    Gravedad(int puntaje, String descripcion) {
        this.puntaje = puntaje;
        this.descripcion = descripcion;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
