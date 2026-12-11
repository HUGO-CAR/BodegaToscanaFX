package org.bodegatoscana.model;

import java.time.Year;

public abstract class Pallet implements Almacenable {
    private final String sscc;
    private String marca;
    private int anioProduccion;
    private int cantidadCajas;
    private String estado;
    private Proveedor proveedor;

    public Pallet(String sscc, String marca, int anioProduccion, int cantidadCajas, String estado, Proveedor proveedor) {
        if (sscc == null || !sscc.matches("\\d{18}")) {
            throw new IllegalArgumentException("El código SSCC debe tener exactamente 18 dígitos numéricos.");
        }
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca comercial es obligatoria.");
        }
        int anioActual = Year.now().getValue();
        if (anioProduccion < 1950 || anioProduccion > anioActual) {
            throw new IllegalArgumentException("El año debe estar entre 1950 y " + anioActual + ".");
        }
        if (cantidadCajas < 1 || cantidadCajas > 120) {
            throw new IllegalArgumentException("La cantidad de cajas debe estar entre 1 y 120.");
        }
        if (proveedor == null) {
            throw new IllegalArgumentException("Debe asociar un proveedor válido.");
        }

        this.sscc = sscc;
        this.marca = marca;
        this.anioProduccion = anioProduccion;
        this.cantidadCajas = cantidadCajas;
        this.estado = (estado == null || estado.isBlank()) ? "Recepcionado" : estado;
        this.proveedor = proveedor;
    }

    public abstract int calcularValorizacion();

    public abstract String getTipo();

    public String getSscc() {
        return sscc;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public int getAnioProduccion() {
        return anioProduccion;
    }

    public void setAnioProduccion(int anioProduccion) {
        this.anioProduccion = anioProduccion;
    }

    public int getCantidadCajas() {
        return cantidadCajas;
    }

    public void setCantidadCajas(int cantidadCajas) {
        this.cantidadCajas = cantidadCajas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    public String getNombreProveedor() {
        return proveedor != null ? proveedor.getRazonSocial() : "";
    }

    public int getValorizacion() {
        return calcularValorizacion();
    }
}
