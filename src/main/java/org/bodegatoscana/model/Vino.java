package org.bodegatoscana.model;

import java.util.List;

public class Vino extends Pallet {
    public static final List<String> CEPAS_VALIDAS = List.of(
            "Cabernet Sauvignon", "Carmenere", "Merlot", "Sauvignon Blanc"
    );
    public static final List<String> TONALIDADES_VALIDAS = List.of(
            "Tinto", "Blanco", "Rosé"
    );

    private String cepa;
    private String tonalidad;

    public Vino(String sscc, String marca, int anioProduccion, int cantidadCajas, String estado,
                Proveedor proveedor, String cepa, String tonalidad) {
        super(sscc, marca, anioProduccion, cantidadCajas, estado, proveedor);
        if (!CEPAS_VALIDAS.contains(cepa)) {
            throw new IllegalArgumentException("Cepa inválida: " + cepa);
        }
        if (!TONALIDADES_VALIDAS.contains(tonalidad)) {
            throw new IllegalArgumentException("Tonalidad inválida: " + tonalidad);
        }
        this.cepa = cepa;
        this.tonalidad = tonalidad;
    }

    @Override
    public int calcularValorizacion() {
        int precioCaja = switch (tonalidad) {
            case "Tinto" -> 12000;
            case "Rosé" -> 13000;
            case "Blanco" -> 14000;
            default -> 0;
        };
        int total = precioCaja * getCantidadCajas();
        if (getCantidadCajas() > 30) {
            total = (int) Math.round(total * 0.90);
        }
        return total;
    }

    @Override
    public String obtenerCondicionAlmacenaje() {
        if ("Tinto".equals(tonalidad)) {
            return "Cava climatizada entre 14°C y 16°C, posición horizontal, sin luz directa.";
        }
        return "Cámara refrigerada entre 8°C y 10°C, humedad controlada 70%.";
    }

    @Override
    public String getTipo() {
        return "Vino";
    }

    public String getCepa() {
        return cepa;
    }

    public void setCepa(String cepa) {
        this.cepa = cepa;
    }

    public String getTonalidad() {
        return tonalidad;
    }

    public void setTonalidad(String tonalidad) {
        this.tonalidad = tonalidad;
    }
}
