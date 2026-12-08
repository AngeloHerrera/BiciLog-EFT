package cl.duoc.bicilog.model;

import cl.duoc.bicilog.exception.ValidacionException;
import java.util.List;

public abstract class OrdenEnvio implements Resumible {
    public static final List<String> ESTADOS_VALIDOS = List.of("Pendiente", "En proceso", "Finalizada");

    private String codigo;
    private String descripcion;
    private int cantidadEnvios;
    private String estado;
    private Remitente remitente;

    protected OrdenEnvio(String codigo, String descripcion, int cantidadEnvios, String estado, Remitente remitente)
            throws ValidacionException {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadEnvios(cantidadEnvios);
        setEstado(estado == null || estado.isBlank() ? "Pendiente" : estado);
        setRemitente(remitente);
    }

    public abstract String getTipo();

    public abstract double calcularValor();

    public String getCodigo() { return codigo; }

    public void setCodigo(String codigo) throws ValidacionException {
        if (codigo == null || !codigo.trim().matches("^ENV-\\d{4}$")) {
            throw new ValidacionException("El código de solicitud debe tener formato ENV-0001.");
        }
        this.codigo = codigo.trim();
    }

    public String getDescripcion() { return descripcion; }

    public void setDescripcion(String descripcion) throws ValidacionException {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new ValidacionException("La descripción de la solicitud es obligatoria.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadEnvios() { return cantidadEnvios; }

    public void setCantidadEnvios(int cantidadEnvios) throws ValidacionException {
        if (cantidadEnvios < 1 || cantidadEnvios > 100) {
            throw new ValidacionException("La cantidad de envíos debe estar entre 1 y 100.");
        }
        this.cantidadEnvios = cantidadEnvios;
    }

    public String getEstado() { return estado; }

    public void setEstado(String estado) throws ValidacionException {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado.trim())) {
            throw new ValidacionException("Estado inválido. Valores permitidos: Pendiente, En proceso o Finalizada.");
        }
        this.estado = estado.trim();
    }

    public Remitente getRemitente() { return remitente; }

    public void setRemitente(Remitente remitente) throws ValidacionException {
        if (remitente == null) {
            throw new ValidacionException("Debe asociar un remitente válido a la solicitud.");
        }
        this.remitente = remitente;
    }
}
