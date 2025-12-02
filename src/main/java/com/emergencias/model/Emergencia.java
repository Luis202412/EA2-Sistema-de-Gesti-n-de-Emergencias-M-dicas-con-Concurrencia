package com.emergencias.model;

import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

public class Emergencia {
    private static final AtomicInteger idCounter = new AtomicInteger(0);

    private final int id;
    private String descripcion;
    private Gravedad gravedad;
    private Ubicacion ubicacion;
    private EstadoEmergencia estado;
    private LocalDateTime horaLlamada;
    private Recurso recursoAsignado;
    private final Object lock = new Object();

    public Emergencia(String descripcion, Gravedad gravedad, Ubicacion ubicacion) {
        this.id = idCounter.incrementAndGet();
        this.descripcion = descripcion;
        this.gravedad = gravedad;
        this.ubicacion = ubicacion;
        this.estado = EstadoEmergencia.PENDIENTE;
        this.horaLlamada = LocalDateTime.now();
    }

    public int getPrioridad() {
        int gravedadPuntaje = gravedad.getPuntaje();
        long minutosEspera = java.time.Duration.between(horaLlamada, LocalDateTime.now()).toMinutes();
        int tiempoPuntaje = (int) Math.min(minutosEspera * 2, 50);

        return gravedadPuntaje + tiempoPuntaje;
    }

    public synchronized void asignarRecurso(Recurso recurso) {
        this.recursoAsignado = recurso;
        this.estado = EstadoEmergencia.EN_CAMINO;
    }

    public synchronized void iniciarAtencion() {
        this.estado = EstadoEmergencia.EN_ATENCION;
    }

    public synchronized void completar() {
        this.estado = EstadoEmergencia.COMPLETADA;
    }

    public int getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Gravedad getGravedad() {
        return gravedad;
    }

    public Ubicacion getUbicacion() {
        return ubicacion;
    }

    public EstadoEmergencia getEstado() {
        return estado;
    }

    public LocalDateTime getHoraLlamada() {
        return horaLlamada;
    }

    public Recurso getRecursoAsignado() {
        return recursoAsignado;
    }

    public long getTiempoEsperaMinutos() {
        return java.time.Duration.between(horaLlamada, LocalDateTime.now()).toMinutes();
    }

    @Override
    public String toString() {
        return String.format("Emergencia #%d - %s [%s] - Estado: %s",
            id, gravedad, ubicacion.getZona(), estado);
    }
}
