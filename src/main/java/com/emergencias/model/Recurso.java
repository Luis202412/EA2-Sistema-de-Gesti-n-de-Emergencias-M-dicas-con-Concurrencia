package com.emergencias.model;

import java.util.concurrent.atomic.AtomicInteger;

public class Recurso {
    private static final AtomicInteger idCounter = new AtomicInteger(0);

    private final int id;
    private final TipoRecurso tipo;
    private EstadoRecurso estado;
    private Ubicacion ubicacionActual;
    private Emergencia emergenciaAsignada;

    public Recurso(TipoRecurso tipo, Ubicacion ubicacionInicial) {
        this.id = idCounter.incrementAndGet();
        this.tipo = tipo;
        this.estado = EstadoRecurso.DISPONIBLE;
        this.ubicacionActual = ubicacionInicial;
    }

    public synchronized boolean asignar(Emergencia emergencia) {
        if (estado == EstadoRecurso.DISPONIBLE) {
            this.estado = EstadoRecurso.EN_CAMINO;
            this.emergenciaAsignada = emergencia;
            return true;
        }
        return false;
    }

    public synchronized void iniciarAtencion() {
        this.estado = EstadoRecurso.OCUPADO;
    }

    public synchronized void liberar() {
        this.estado = EstadoRecurso.DISPONIBLE;
        this.emergenciaAsignada = null;
    }

    public synchronized void marcarNoDisponible() {
        this.estado = EstadoRecurso.NO_DISPONIBLE;
    }

    public int getId() {
        return id;
    }

    public TipoRecurso getTipo() {
        return tipo;
    }

    public EstadoRecurso getEstado() {
        return estado;
    }

    public Ubicacion getUbicacionActual() {
        return ubicacionActual;
    }

    public void setUbicacionActual(Ubicacion ubicacion) {
        this.ubicacionActual = ubicacion;
    }

    public Emergencia getEmergenciaAsignada() {
        return emergenciaAsignada;
    }

    public String getNombre() {
        return tipo.getNombre() + " #" + id;
    }

    @Override
    public String toString() {
        return String.format("%s - Estado: %s", getNombre(), estado);
    }
}
