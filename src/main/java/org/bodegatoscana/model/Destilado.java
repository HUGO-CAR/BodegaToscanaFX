package org.bodegatoscana.model;

import java.util.List;

public class Destilado extends Pallet {
    public static final List<String> SABORES_VALIDOS = List.of(
            "Neutro", "Cítrico", "Herbal", "Especiado"
    );

    private double gradoAlcoholico;
    private String sabor;

    public Destilado(String sscc, String marca, int anioProduccion, int cantidadCajas, String estado,
                     Proveedor proveedor, double gradoAlcoholico, String sabor) {
        super(sscc, marca, anioProduccion, cantidadCajas, estado, proveedor);
        if (gradoAlcoholico < 15.0 || gradoAlcoholico > 60.0) {
            throw new IllegalArgumentException("El grado alcohólico debe estar entre 15,0° y 60,0°.");
        }
        if (!SABORES_VALIDOS.contains(sabor)) {
            throw new IllegalArgumentException("Sabor inválido: " + sabor);
        }
        this.gradoAlcoholico = gradoAlcoholico;
        this.sabor = sabor;
    }

    @Override
    public int calcularValorizacion() {
        int precioCaja = "Neutro".equals(sabor) ? 28000 : 32000;
        int total = precioCaja * getCantidadCajas();
        if (getCantidadCajas() > 30) {
            total = (int) Math.round(total * 0.85);
        }
        return total;
    }

    @Override
    public String obtenerCondicionAlmacenaje() {
        return "Bodega seca ventilada (15°C - 20°C), botellas en posición vertical, lejos de fuentes de calor.";
    }

    @Override
    public String getTipo() {
        return "Destilado";
    }

    public double getGradoAlcoholico() {
        return gradoAlcoholico;
    }

    public void setGradoAlcoholico(double gradoAlcoholico) {
        this.gradoAlcoholico = gradoAlcoholico;
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        this.sabor = sabor;
    }
}