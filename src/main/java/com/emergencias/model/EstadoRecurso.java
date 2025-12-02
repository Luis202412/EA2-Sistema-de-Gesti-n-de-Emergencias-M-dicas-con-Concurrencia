package com.emergencias.model;

public enum EstadoRecurso {
    DISPONIBLE("Disponible"),
    EN_CAMINO("En Camino"),
    OCUPADO("Ocupado"),
    NO_DISPONIBLE("No Disponible");

    private final String descripcion;

    EstadoRecurso(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
