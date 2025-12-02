package com.emergencias.service;

import com.emergencias.model.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.List;

public class MonitorSistema {
    private final GestorEmergencias gestorEmergencias;
    private final ScheduledExecutorService scheduler;
    private volatile boolean activo;
    private EstadisticasSistema estadisticas;

    public MonitorSistema(GestorEmergencias gestorEmergencias) {
        this.gestorEmergencias = gestorEmergencias;
        this.scheduler = Executors.newScheduledThreadPool(1);
        this.activo = false;
        this.estadisticas = new EstadisticasSistema();
    }

    public void iniciar(int intervaloSegundos) {
        if (!activo) {
            activo = true;
            scheduler.scheduleAtFixedRate(
                this::actualizarEstadisticas,
                0,
                intervaloSegundos,
                TimeUnit.SECONDS
            );
        }
    }

    public void detener() {
        activo = false;
        scheduler.shutdown();
    }

    private void actualizarEstadisticas() {
        List<Emergencia> activas = gestorEmergencias.getEmergenciasActivas();
        List<Emergencia> completadas = gestorEmergencias.getEmergenciasCompletadas();
        List<Recurso> recursos = gestorEmergencias.getRecursos();

        estadisticas.totalEmergencias = activas.size() + completadas.size();
        estadisticas.emergenciasActivas = activas.size();
        estadisticas.emergenciasCompletadas = completadas.size();

        estadisticas.emergenciasPendientes = (int) activas.stream()
            .filter(e -> e.getEstado() == EstadoEmergencia.PENDIENTE)
            .count();

        estadisticas.emergenciasEnCamino = (int) activas.stream()
            .filter(e -> e.getEstado() == EstadoEmergencia.EN_CAMINO)
            .count();

        estadisticas.emergenciasEnAtencion = (int) activas.stream()
            .filter(e -> e.getEstado() == EstadoEmergencia.EN_ATENCION)
            .count();

        estadisticas.recursosDisponibles = (int) recursos.stream()
            .filter(r -> r.getEstado() == EstadoRecurso.DISPONIBLE)
            .count();

        estadisticas.recursosEnCamino = (int) recursos.stream()
            .filter(r -> r.getEstado() == EstadoRecurso.EN_CAMINO)
            .count();

        estadisticas.recursosOcupados = (int) recursos.stream()
            .filter(r -> r.getEstado() == EstadoRecurso.OCUPADO)
            .count();

        if (!activas.isEmpty()) {
            double promedioEspera = activas.stream()
                .mapToLong(Emergencia::getTiempoEsperaMinutos)
                .average()
                .orElse(0.0);
            estadisticas.tiempoPromedioEsperaMinutos = promedioEspera;
        }
    }

    public EstadisticasSistema getEstadisticas() {
        return estadisticas;
    }

    public static class EstadisticasSistema {
        public int totalEmergencias;
        public int emergenciasActivas;
        public int emergenciasCompletadas;
        public int emergenciasPendientes;
        public int emergenciasEnCamino;
        public int emergenciasEnAtencion;
        public int recursosDisponibles;
        public int recursosEnCamino;
        public int recursosOcupados;
        public double tiempoPromedioEsperaMinutos;

        @Override
        public String toString() {
            return String.format(
                "Total: %d | Activas: %d | Completadas: %d | Pendientes: %d | " +
                "Recursos Disponibles: %d | Tiempo Promedio Espera: %.1f min",
                totalEmergencias, emergenciasActivas, emergenciasCompletadas,
                emergenciasPendientes, recursosDisponibles, tiempoPromedioEsperaMinutos
            );
        }
    }
}
