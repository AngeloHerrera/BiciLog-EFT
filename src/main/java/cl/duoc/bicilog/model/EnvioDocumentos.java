package cl.duoc.bicilog.model;

import cl.duoc.bicilog.exception.ValidacionException;

public class EnvioDocumentos extends OrdenEnvio {
    public static final String TIPO = "EnvioDocumentos";
    private int kilometros;
    private String prioridad;

    public EnvioDocumentos(String codigo, String descripcion, int cantidadEnvios, String estado,
                           Remitente remitente, int kilometros, String prioridad) throws ValidacionException {
        super(codigo, descripcion, cantidadEnvios, estado, remitente);
        setKilometros(kilometros);
        setPrioridad(prioridad);
    }

    public int getKilometros() { return kilometros; }

    public void setKilometros(int kilometros) throws ValidacionException {
        if (kilometros < 1 || kilometros > 500) {
            throw new ValidacionException("Los kilómetros deben estar entre 1 y 500.");
        }
        this.kilometros = kilometros;
    }

    public String getPrioridad() { return prioridad; }

    public void setPrioridad(String prioridad) throws ValidacionException {
        if (prioridad == null || (!prioridad.equalsIgnoreCase("normal") && !prioridad.equalsIgnoreCase("urgente"))) {
            throw new ValidacionException("La prioridad debe ser 'normal' o 'urgente'.");
        }
        this.prioridad = prioridad.toLowerCase();
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularValor() {
        double tarifa = prioridad.equals("urgente") ? 150.0 : 50.0;
        return getCantidadEnvios() * kilometros * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return String.format("%s [%s] - %s (%d envíos, %d km, prioridad %s) -> $%.0f",
                getCodigo(), TIPO, getDescripcion(), getCantidadEnvios(), kilometros, prioridad, calcularValor());
    }
}
