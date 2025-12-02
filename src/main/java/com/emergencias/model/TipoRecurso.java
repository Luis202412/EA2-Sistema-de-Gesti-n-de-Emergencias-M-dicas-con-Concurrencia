package com.emergencias.model;

public enum TipoRecurso {
    AMBULANCIA_BASICA("Ambulancia Básica"),
    AMBULANCIA_MEDICALIZADA("Ambulancia Medicalizada"),
    EQUIPO_PARAMEDICO("Equipo Paramédico"),
    EQUIPO_ESPECIALIZADO("Equipo Especializado");

    private final String nombre;

    TipoRecurso(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
