package com.emergencias.model;

public class Ubicacion {
    private final double latitud;
    private final double longitud;
    private final String zona;

    public Ubicacion(double latitud, double longitud, String zona) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.zona = zona;
    }

    public double calcularDistancia(Ubicacion otra) {
        double R = 6371;
        double dLat = Math.toRadians(otra.latitud - this.latitud);
        double dLon = Math.toRadians(otra.longitud - this.longitud);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(this.latitud)) *
                   Math.cos(Math.toRadians(otra.latitud)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    public double getLatitud() {
        return latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public String getZona() {
        return zona;
    }

    @Override
    public String toString() {
        return zona + " (" + String.format("%.4f", latitud) + ", " + String.format("%.4f", longitud) + ")";
    }
}
