package com.emergencias.service;

import com.emergencias.model.*;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GeneradorEmergencias {
    private final GestorEmergencias gestorEmergencias;
    private final ScheduledExecutorService scheduler;
    private final Random random;
    private volatile boolean activo;

    private static final String[] DESCRIPCIONES_CRITICAS = {
        "Infarto agudo de miocardio",
        "Accidente de tránsito con lesiones graves",
        "Paro cardiorrespiratorio",
        "Hemorragia severa"
    };

    private static final String[] DESCRIPCIONES_GRAVES = {
        "Fractura múltiple",
        "Quemaduras de segundo grado",
        "Crisis hipertensiva",
        "Dificultad respiratoria severa"
    };

    private static final String[] DESCRIPCIONES_MODERADAS = {
        "Dolor abdominal intenso",
        "Esguince severo",
        "Fiebre alta persistente",
        "Herida que requiere suturas"
    };

    private static final String[] DESCRIPCIONES_LEVES = {
        "Dolor de cabeza intenso",
        "Corte superficial",
        "Mareos y náuseas",
        "Reacción alérgica leve"
    };

    private static final String[] ZONAS = {
        "Norte", "Sur", "Este", "Oeste", "Centro",
        "Laureles", "Poblado", "Belén", "Envigado", "Sabaneta"
    };

    public GeneradorEmergencias(GestorEmergencias gestorEmergencias) {
        this.gestorEmergencias = gestorEmergencias;
        this.scheduler = Executors.newScheduledThreadPool(1);
        this.random = new Random();
        this.activo = false;
    }

    public void iniciar(int intervaloSegundos) {
        if (!activo) {
            activo = true;
            scheduler.scheduleAtFixedRate(
                this::generarEmergenciaAleatoria,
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

    private void generarEmergenciaAleatoria() {
        Gravedad gravedad = seleccionarGravedad();
        String descripcion = seleccionarDescripcion(gravedad);
        Ubicacion ubicacion = generarUbicacionAleatoria();

        Emergencia emergencia = new Emergencia(descripcion, gravedad, ubicacion);
        gestorEmergencias.ingresarLlamada(emergencia);
    }

    private Gravedad seleccionarGravedad() {
        int probabilidad = random.nextInt(100);

        if (probabilidad < 10) {
            return Gravedad.CRITICO;
        } else if (probabilidad < 30) {
            return Gravedad.GRAVE;
        } else if (probabilidad < 60) {
            return Gravedad.MODERADO;
        } else {
            return Gravedad.LEVE;
        }
    }

    private String seleccionarDescripcion(Gravedad gravedad) {
        switch (gravedad) {
            case CRITICO:
                return DESCRIPCIONES_CRITICAS[random.nextInt(DESCRIPCIONES_CRITICAS.length)];
            case GRAVE:
                return DESCRIPCIONES_GRAVES[random.nextInt(DESCRIPCIONES_GRAVES.length)];
            case MODERADO:
                return DESCRIPCIONES_MODERADAS[random.nextInt(DESCRIPCIONES_MODERADAS.length)];
            case LEVE:
                return DESCRIPCIONES_LEVES[random.nextInt(DESCRIPCIONES_LEVES.length)];
            default:
                return "Emergencia desconocida";
        }
    }

    private Ubicacion generarUbicacionAleatoria() {
        double latitud = 6.20 + (random.nextDouble() * 0.15);
        double longitud = -75.60 + (random.nextDouble() * 0.10);
        String zona = ZONAS[random.nextInt(ZONAS.length)];

        return new Ubicacion(latitud, longitud, zona);
    }
}
