package com.emergencias.model;

public enum EstadoEmergencia {
    PENDIENTE("Pendiente"),
    EN_CAMINO("En Camino"),
    EN_ATENCION("En Atención"),
    COMPLETADA("Completada"),
    CANCELADA("Cancelada");

    private final String descripcion;

    EstadoEmergencia(String descripcion) {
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
