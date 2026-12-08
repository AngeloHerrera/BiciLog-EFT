package cl.duoc.bicilog.model;

import cl.duoc.bicilog.exception.ValidacionException;

public class EnvioPaquete extends OrdenEnvio {
    public static final String TIPO = "EnvioPaquete";
    private String tamano;
    private String proteccion;

    public EnvioPaquete(String codigo, String descripcion, int cantidadEnvios, String estado,
                        Remitente remitente, String tamano, String proteccion) throws ValidacionException {
        super(codigo, descripcion, cantidadEnvios, estado, remitente);
        setTamano(tamano);
        setProteccion(proteccion);
    }

    public String getTamano() { return tamano; }

    public void setTamano(String tamano) throws ValidacionException {
        if (tamano == null || (!tamano.equalsIgnoreCase("pequeño") && !tamano.equalsIgnoreCase("mediano"))) {
            throw new ValidacionException("El tamaño debe ser 'pequeño' o 'mediano'.");
        }
        this.tamano = tamano.toLowerCase();
    }

    public String getProteccion() { return proteccion; }

    public void setProteccion(String proteccion) throws ValidacionException {
        if (proteccion == null || (!proteccion.equalsIgnoreCase("simple") && !proteccion.equalsIgnoreCase("reforzada"))) {
            throw new ValidacionException("La protección debe ser 'simple' o 'reforzada'.");
        }
        this.proteccion = proteccion.toLowerCase();
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularValor() {
        double base = tamano.equals("mediano") ? 3500.0 : 2000.0;
        double recargo = proteccion.equals("reforzada") ? 500.0 : 0.0;
        return getCantidadEnvios() * (base + recargo);
    }

    @Override
    public String obtenerResumen() {
        return String.format("%s [%s] - %s (%d envíos, tamaño %s, protección %s) -> $%.0f",
                getCodigo(), TIPO, getDescripcion(), getCantidadEnvios(), tamano, proteccion, calcularValor());
    }
}
