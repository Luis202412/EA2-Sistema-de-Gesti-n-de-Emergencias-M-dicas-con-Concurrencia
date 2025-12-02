package com.emergencias.service;

import com.emergencias.model.*;
import java.util.concurrent.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;

public class GestorEmergencias {
    private final PriorityBlockingQueue<Emergencia> colaEmergencias;
    private final CopyOnWriteArrayList<Recurso> recursos;
    private final CopyOnWriteArrayList<Emergencia> emergenciasActivas;
    private final CopyOnWriteArrayList<Emergencia> emergenciasCompletadas;
    private final ExecutorService executorOperadores;
    private final ExecutorService executorDespachadores;
    private final ExecutorService executorAmbulancia;
    private final BlockingQueue<Emergencia> colaLlamadas;
    private final LinkedBlockingDeque<String> mensajes;
    private final ScheduledExecutorService schedulerFallos;
    private volatile boolean activo;
    private volatile boolean fallosActivos;

    public GestorEmergencias(int numOperadores, int numDespachadores) {
        this.colaEmergencias = new PriorityBlockingQueue<>(50,
            Comparator.comparingInt(Emergencia::getPrioridad).reversed());
        this.recursos = new CopyOnWriteArrayList<>();
        this.emergenciasActivas = new CopyOnWriteArrayList<>();
        this.emergenciasCompletadas = new CopyOnWriteArrayList<>();
        this.executorOperadores = Executors.newFixedThreadPool(numOperadores);
        this.executorDespachadores = Executors.newFixedThreadPool(numDespachadores);
        this.executorAmbulancia = Executors.newCachedThreadPool();
        this.colaLlamadas = new LinkedBlockingQueue<>();
        this.mensajes = new LinkedBlockingDeque<>(200);
        this.schedulerFallos = Executors.newScheduledThreadPool(1);
        this.activo = true;
        this.fallosActivos = false;

        inicializarRecursos();
    }

    private void inicializarRecursos() {
        String[] zonas = {"Norte", "Sur", "Este", "Oeste", "Centro"};
        for (int i = 0; i < 5; i++) {
            double lat = 6.25 + (Math.random() * 0.1);
            double lon = -75.57 + (Math.random() * 0.1);
            Ubicacion ubicacion = new Ubicacion(lat, lon, zonas[i]);

            recursos.add(new Recurso(TipoRecurso.AMBULANCIA_BASICA, ubicacion));
            recursos.add(new Recurso(TipoRecurso.AMBULANCIA_MEDICALIZADA, ubicacion));
        }
        recursos.add(new Recurso(TipoRecurso.EQUIPO_ESPECIALIZADO,
            new Ubicacion(6.25, -75.57, "Centro")));
    }

    public void iniciar() {
        for (int i = 0; i < 3; i++) {
            executorDespachadores.submit(new Despachador(i + 1));
        }
        for (int i = 0; i < 3; i++) {
            executorOperadores.submit(new Operador(i + 1));
        }
        iniciarSimulacionFallos();
    }

    public void registrarEmergencia(Emergencia emergencia) {
        emergenciasActivas.add(emergencia);
        colaEmergencias.offer(emergencia);
    }

    public void ingresarLlamada(Emergencia emergencia) {
        colaLlamadas.offer(emergencia);
        publicarMensaje("Llamada recibida #" + emergencia.getId() + " - " + emergencia.getGravedad());
    }

    public List<Emergencia> getEmergenciasActivas() {
        return new ArrayList<>(emergenciasActivas);
    }

    public List<Emergencia> getEmergenciasPendientes() {
        List<Emergencia> pendientes = new ArrayList<>();
        for (Emergencia e : emergenciasActivas) {
            if (e.getEstado() == EstadoEmergencia.PENDIENTE) {
                pendientes.add(e);
            }
        }
        return pendientes;
    }

    public List<Recurso> getRecursos() {
        return new ArrayList<>(recursos);
    }

    public List<Emergencia> getEmergenciasCompletadas() {
        return new ArrayList<>(emergenciasCompletadas);
    }

    public int getRecursosDisponibles() {
        return (int) recursos.stream()
            .filter(r -> r.getEstado() == EstadoRecurso.DISPONIBLE)
            .count();
    }

    public void detener() {
        activo = false;
        executorOperadores.shutdown();
        executorDespachadores.shutdown();
        executorAmbulancia.shutdown();
        schedulerFallos.shutdown();
    }

    public void publicarMensaje(String mensaje) {
        if (mensajes.remainingCapacity() == 0) {
            mensajes.pollFirst();
        }
        mensajes.offerLast(mensaje);
    }

    public List<String> getMensajes() {
        return new ArrayList<>(mensajes);
    }

    public void activarSimulacionFallos(boolean activo) {
        this.fallosActivos = activo;
    }

    private class Despachador implements Runnable {
        private final int id;

        public Despachador(int id) {
            this.id = id;
        }

        @Override
        public void run() {
            Thread.currentThread().setName("Despachador-" + id);

            while (activo) {
                try {
                    Emergencia emergencia = colaEmergencias.poll(1, TimeUnit.SECONDS);

                    if (emergencia != null && emergencia.getEstado() == EstadoEmergencia.PENDIENTE) {
                        Recurso recursoAsignado = buscarRecursoOptimo(emergencia);

                        if (recursoAsignado != null) {
                            if (recursoAsignado.asignar(emergencia)) {
                                emergencia.asignarRecurso(recursoAsignado);
                                publicarMensaje("Despachador " + id + " asignó " + recursoAsignado.getNombre() + " a emergencia #" + emergencia.getId());
                                executorAmbulancia.submit(new MovimientoAmbulancia(recursoAsignado, emergencia));
                            } else {
                                colaEmergencias.offer(emergencia);
                            }
                        } else {
                            colaEmergencias.offer(emergencia);
                            Thread.sleep(2000);
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        private Recurso buscarRecursoOptimo(Emergencia emergencia) {
            Recurso mejorRecurso = null;
            double menorDistancia = Double.MAX_VALUE;

            for (Recurso recurso : recursos) {
                if (recurso.getEstado() == EstadoRecurso.DISPONIBLE) {
                    if (emergencia.getGravedad() == Gravedad.CRITICO &&
                        recurso.getTipo() != TipoRecurso.AMBULANCIA_MEDICALIZADA &&
                        recurso.getTipo() != TipoRecurso.EQUIPO_ESPECIALIZADO) {
                        continue;
                    }

                    double distancia = recurso.getUbicacionActual()
                        .calcularDistancia(emergencia.getUbicacion());

                    if (distancia < menorDistancia) {
                        menorDistancia = distancia;
                        mejorRecurso = recurso;
                    }
                }
            }

            return mejorRecurso;
        }
    }

    private class Operador implements Runnable {
        private final int id;

        public Operador(int id) {
            this.id = id;
        }

        @Override
        public void run() {
            Thread.currentThread().setName("Operador-" + id);
            while (activo) {
                try {
                    Emergencia e = colaLlamadas.poll(1, TimeUnit.SECONDS);
                    if (e != null) {
                        registrarEmergencia(e);
                        publicarMensaje("Operador " + id + " registró emergencia #" + e.getId());
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    private class MovimientoAmbulancia implements Runnable {
        private final Recurso recurso;
        private final Emergencia emergencia;

        public MovimientoAmbulancia(Recurso recurso, Emergencia emergencia) {
            this.recurso = recurso;
            this.emergencia = emergencia;
        }

        @Override
        public void run() {
            try {
                double distancia = recurso.getUbicacionActual()
                    .calcularDistancia(emergencia.getUbicacion());
                long tiempoViaje = (long) (distancia * 5 * 60);

                Thread.sleep(Math.min(tiempoViaje, 10000));

                recurso.setUbicacionActual(emergencia.getUbicacion());
                recurso.iniciarAtencion();
                emergencia.iniciarAtencion();
                publicarMensaje(recurso.getNombre() + " llegó a emergencia #" + emergencia.getId());

                long tiempoAtencion = 5000 + (long) (Math.random() * 10000);
                Thread.sleep(tiempoAtencion);

                emergencia.completar();
                emergenciasActivas.remove(emergencia);
                emergenciasCompletadas.add(emergencia);
                recurso.liberar();
                publicarMensaje(recurso.getNombre() + " completó atención de emergencia #" + emergencia.getId());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void iniciarSimulacionFallos() {
        Random rnd = new Random();
        schedulerFallos.scheduleAtFixedRate(() -> {
            if (!fallosActivos) {
                return;
            }
            if (recursos.isEmpty()) {
                return;
            }
            Recurso r = recursos.get(rnd.nextInt(recursos.size()));
            if (r.getEstado() == EstadoRecurso.DISPONIBLE) {
                r.marcarNoDisponible();
                publicarMensaje(r.getNombre() + " marcado como no disponible");
                executorAmbulancia.submit(() -> {
                    try {
                        Thread.sleep(3000 + rnd.nextInt(4000));
                        r.liberar();
                        publicarMensaje(r.getNombre() + " volvió a estar disponible");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
        }, 5, 10, TimeUnit.SECONDS);
    }
}
